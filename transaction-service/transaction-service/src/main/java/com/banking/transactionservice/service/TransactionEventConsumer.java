package com.banking.transactionservice.service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import com.banking.transactionservice.entity.Transaction;
import com.banking.transactionservice.entity.TransactionStatus;
import com.banking.transactionservice.repository.TransationRepostitory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@Service
@Slf4j
@RequiredArgsConstructor
public class TransactionEventConsumer {
	
	private  final TransationRepostitory transactionRepo;
	private final RedisTemplate<String, String> redisTemplate;
	private final KafkaTemplate<String, Object> kafkaTemplate;
	private final TransactionService transactionService;
	private static final String TRANSACTION_OTP_GENERATED_TOPIC="transaction.otp.generated";
	private static final int tokenExpiry=5;
	@KafkaListener(topics="varification.required", groupId = "transaction-group")
	public void verificationRequired(@Payload Map<String,Object> payload)
	{
		try {
			log.info("transaction varification started");
			String accountNo=(String) payload.get("accountNo");
			String id=(String) payload.get("transactionId");
			String reason=(String) payload.get("reason");
			Transaction transaction=transactionRepo.findById(id)
					.orElseThrow(()->new RuntimeException("no transaction found"));
			if(transaction.getStatus()!=TransactionStatus.PROCESSING)
			{
				log.warn("transaction not in the processing state - skippking "+ id);
				return;
			}
			String otp=String.format("%06d", (int)(Math.random()*900000)+100000);
			
			String otpKey="verfication:otp"+id;
			redisTemplate.opsForValue().set(otpKey,otp,tokenExpiry,TimeUnit.MINUTES);;
			
			transaction.setStatus(TransactionStatus.PENDING_VERIFICATION);
			transactionRepo.save(transaction);
			Map<String, Object>otpEvent=new HashMap<String, Object>();
			otpEvent.put("accountNo", accountNo);
			otpEvent.put("transactionId", id);
			otpEvent.put("reason", reason);
			otpEvent.put("otp", otp);
			otpEvent.put("amount", payload.get("amount"));
			kafkaTemplate.send(TRANSACTION_OTP_GENERATED_TOPIC,id,otpEvent);
		}
		catch(Exception ex)
		{
			log.error(ex.getMessage());
		}
	}
	
	
	@KafkaListener(topics = "fraud.check.safe", groupId = "transaction-group")
	public void consumeFraudCheckCleanResult(@Payload Map<String,Object> payload)
	{
		try {
			String id=(String) payload.get("transactionId");
			transactionService.processCleanResult(id);
		}
		catch(Exception ex)
		{
		log.warn(ex.getMessage());
		}
	}

}
