package com.banking.account_service.service;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountEventConsumer {
	
	private final AccountService accountService;
	
	@KafkaListener(topics="transaction.completed" ,groupId = "account-service-group")
	public void consumeCompletedTransaction(@Payload Map<String,Object> payload)
	{
		try {
			log.info("transaction.completed called..");
			String id=(String) payload.get("receiverAccountNo");
			BigDecimal amount = new BigDecimal(
				    payload.get("amount").toString()
					);;
			accountService.creditBalance(id, amount);			
		}
		catch(Exception ex){
			log.info("Error while crediting amount to the account");
		}
	}
	
	
	@KafkaListener(topics="fraud.detected" ,groupId = "account-service-group")
	public void blockFraudAcc(@Payload Map<String,Object> payload)
	{
		try {
			log.info("fraud is detected blocking account");
			String id=(String) payload.get("senderAccountNumber");
			accountService.blockAcc(id);
		}
		catch(Exception ex){
			log.info(ex.getMessage());
		}
	}
	
	

}