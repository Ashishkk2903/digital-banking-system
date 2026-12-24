package com.banking.frauddetectionservice.service;

import java.util.Map;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FraudDetectionEventConsumer {
	private final FraudDetectionService fraudDetectionService;
	
	@KafkaListener(topics = "transaction.initiated",groupId = "fraud-service-group")
	public void consumeTransacationInitiated(@Payload Map<String,Object> payload)
	{
		try {
			fraudDetectionService.checkTransaction(payload);
		}catch(Exception ex){
			
		}
		
	}

}
