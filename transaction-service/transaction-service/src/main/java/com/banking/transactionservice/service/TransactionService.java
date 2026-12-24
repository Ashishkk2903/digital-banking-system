package com.banking.transactionservice.service;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.banking.transactionservice.client.AccountServiceClient;
import com.banking.transactionservice.dto.TransactionResponce;
import com.banking.transactionservice.dto.TransferRequest;
import com.banking.transactionservice.entity.Transaction;
import com.banking.transactionservice.entity.TransactionStatus;
import com.banking.transactionservice.entity.TransactionType;
import com.banking.transactionservice.event.TransactionCompletedEvent;
import com.banking.transactionservice.event.TransactionInitiatedEvent;
import com.banking.transactionservice.repository.TransationRepostitory;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class TransactionService {
	
	private  final TransationRepostitory transactionRepo;
	private final AccountServiceClient accountServiceClient;
	private final KafkaTemplate<String, Object> kafkaTemplate;
	private final RedisTemplate<String, String> redisTemplate;
	
	public static final String TRANSACTION_INITIATED_TOPIC="transaction.initiated";
	public static final String TRANSACTION_COMPLETED_TOPIC="transaction.completed";
	public static final String TRANSACTION_REFUNDED_TOPIC="transaction.refunded";
	public static final String FRAUD_DETECTED="fraud.detected";
	

	public TransactionResponce transfer(@Valid TransferRequest req) {
		//saga:step1
		accountServiceClient.deductBalance(req.getAmount(),req.getSenderAccountNo());
		Transaction transaction=Transaction.builder()
				.senderAccountNo(req.getSenderAccountNo())
				.receiverAccountNo(req.getReceiverAccountNo())
				.amount(req.getAmount())
				.type(TransactionType.TRANSFER)
				.status(TransactionStatus.PROCESSING)
				.Description(req.getDescription())
				.referenceNo(UUID.randomUUID().toString())
				.build();
		
		Transaction savedTransaction=transactionRepo.save(transaction);
		//saga step2:publish for fraud check
		TransactionInitiatedEvent transactionInitiatedEvent=new 
				TransactionInitiatedEvent(savedTransaction.getId(),
						savedTransaction.getSenderAccountNo(), 
					savedTransaction.getReceiverAccountNo(),
					savedTransaction.getAmount(),
				savedTransaction.getDescription());
		kafkaTemplate.send(TRANSACTION_INITIATED_TOPIC,savedTransaction.getId(),transactionInitiatedEvent);
		return mapToResponce(savedTransaction);
	}
	
	private TransactionResponce mapToResponce(Transaction savedTransaction) {

	    return TransactionResponce.builder()
	            .senderAccountNo(savedTransaction.getSenderAccountNo())
	            .receiverAccountNo(savedTransaction.getReceiverAccountNo())
	            .amount(savedTransaction.getAmount())
	            .type(savedTransaction.getType())
	            .status(savedTransaction.getStatus())
	            .Description(savedTransaction.getDescription())
	            .failureReason(savedTransaction.getFailureReason())
	            .referenceNo(savedTransaction.getReferenceNo())
	            .createdAt(savedTransaction.getCreatedAt())
	            .completedt(savedTransaction.getCompletedt())
	            .build();
	}

	public List<TransactionResponce> getTransactionHistory(String id) {
		return transactionRepo.findBySenderAccountNoOrderByCreatedAtDesc(id)
				.stream()
				.map(a->mapToResponce(a))
				.collect(Collectors.toList());
	}

	public TransactionResponce getTransaction(String id) {
		return mapToResponce(transactionRepo.findById(id)
				.orElseThrow(()-> new RuntimeException("transaction not found!")));
	}

	public Object verifyOtp(String id, String otp) {
		log.info("otp verification for transaction id "+id);
		Transaction transaction=transactionRepo.findById(id).orElseThrow(()->
		new RuntimeException("transaction not found"));
		String key="verfication:otp"+id;
		String storedOtp=redisTemplate.opsForValue().get(key);
		if(storedOtp==null)
		{
			log.warn("Otp expired!");
			compansateTransaction(transaction,"otp Expired so Transactin cancled and"
					+ " amount refunded");
			return mapToResponce(transaction);
		}
		if(!storedOtp.equals(otp))
		{
			redisTemplate.delete(key);
			blockAccountAndCompensate(transaction,"wrong otp entered,transaction is cancelled and accout is "
					+ "blocked for security");
			return mapToResponce(transaction);
		}
		redisTemplate.delete(key);
		completeTransaction(transaction);
		
		return mapToResponce(transaction);
	}

	private void completeTransaction(Transaction transaction) {
		transaction.setStatus(TransactionStatus.COMPLETED);
		transaction.setCompletedt(LocalDateTime.now());
		transactionRepo.save(transaction);
		TransactionCompletedEvent transactionCompletedEvent=new
				TransactionCompletedEvent(transaction.getId(), 
						transaction.getSenderAccountNo(),
						transaction.getReceiverAccountNo(), 
						transaction.getAmount(),transaction.getDescription());
		
		kafkaTemplate.send(TRANSACTION_COMPLETED_TOPIC,transaction.getId(),transactionCompletedEvent).whenComplete((result, ex) -> {
		    if (ex != null) {
		        log.error("Failed to publish transaction.completed event", ex);
		    } else {
		        log.info("Transaction completed event published. Topic: {}, Partition: {}, Offset: {}",
		                result.getRecordMetadata().topic(),
		                result.getRecordMetadata().partition(),
		                result.getRecordMetadata().offset());
		    }
		});;
		
		
		
		
	}

	private void blockAccountAndCompensate(Transaction transaction, String reason) {
		log.info("blockAccountAndCompensate process started");
		Map<String, Object> fraudDetectedEvent = new HashMap<>();
		fraudDetectedEvent.put("transactionId", transaction.getId());
		fraudDetectedEvent.put("senderAccountNumber", transaction.getSenderAccountNo());
		fraudDetectedEvent.put("amount", transaction.getAmount());
		fraudDetectedEvent.put("reason", reason);
		kafkaTemplate.send(FRAUD_DETECTED,transaction.getSenderAccountNo(),fraudDetectedEvent);	
		compansateTransaction(transaction, reason);
	}

	private void compansateTransaction(Transaction transaction, String reason) {
		log.warn("saga compensation- refunding ");
		
		accountServiceClient.creditBalance(transaction.getAmount(),transaction.getSenderAccountNo());
		transaction.setStatus(TransactionStatus.FLAGGED);
		transaction.setFailureReason("saga compensation executed and amount refunded "
				+ "at " + LocalDateTime.now());
		transactionRepo.save(transaction);
		
		Map<String, Object> refundEvent = new HashMap<>();
        refundEvent.put("transactionId", transaction.getId());
        refundEvent.put("senderAccountNumber", transaction.getSenderAccountNo());
        refundEvent.put("amount", transaction.getAmount());
        refundEvent.put("reason", reason);
        kafkaTemplate.send(TRANSACTION_REFUNDED_TOPIC,transaction.getId(),refundEvent);
	}

	public void processCleanResult(String id) {
		Transaction transaction=transactionRepo.findById(id)
		.orElseThrow(()-> new RuntimeException("transaction not found!"));
		if(transaction.getStatus()!= TransactionStatus.PROCESSING)
		{
			log.warn("the transaction is not in the processing state");
			return;
		}
		completeTransaction(transaction);
		
	}

}

