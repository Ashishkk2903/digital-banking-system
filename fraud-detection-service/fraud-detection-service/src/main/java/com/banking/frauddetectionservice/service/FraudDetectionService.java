package com.banking.frauddetectionservice.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.banking.frauddetectionservice.client.AccountServiceClient;
import com.banking.frauddetectionservice.model.FraudCheckResult;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class FraudDetectionService {
	
	private final AccountServiceClient accountServiceClient;
	private final KafkaTemplate<String, Object> kafkaTemplate;
	private final RedisTemplate<String, String> redisTemplate;
	private static final String VERIFICATION_REQUIRED_TOPIC="varification.required";
	private static final String FRAUD_CHECK_SAFE_RESULT="fraud.check.safe";
	@Value("${fraud.suspicious-amount-multiplier}")
	private double suspiciousAmountMultiplyer;
	
	@Value("${fraud.max-balance-percentage}")
	private double maxBalancePercentage;
	
	@Value("${fraud.maxtransaction-per-min}")
	private  int  minimumVelocity;
	public void checkTransaction(Map<String,Object> Payload)
	{
		String transactionId=(String) Payload.get("transactionId");
		String accountNo=(String) Payload.get("senderAccountNo");
		BigDecimal amount=new BigDecimal(Payload.get("amount").toString());
		BigDecimal balance=accountServiceClient.getBalance(accountNo);
		FraudCheckResult result=performFraudChecks(accountNo,amount,balance);
		if(result.isFraud())
		{	Map<String,Object> verificationEvent=new HashMap();
		verificationEvent.put("accountNo", accountNo);
		verificationEvent.put("transactionId", transactionId);
		verificationEvent.put("reason", result.getReason());
		verificationEvent.put("amount", amount);
		kafkaTemplate.send(VERIFICATION_REQUIRED_TOPIC,transactionId,verificationEvent);	
		}else {
			Map<String,Object> TransactionSafeEvent=new HashMap();
			TransactionSafeEvent.put("accountNo", accountNo);
			TransactionSafeEvent.put("transactionId", transactionId);
			TransactionSafeEvent.put("reason", null);
			TransactionSafeEvent.put("isFraud", false);
			kafkaTemplate.send(FRAUD_CHECK_SAFE_RESULT,transactionId,TransactionSafeEvent);
		}
	}

	private FraudCheckResult performFraudChecks(String accountNo, 
			BigDecimal amount, BigDecimal balance) {
		
		if(isVelocityExceeded(accountNo))
		{
			return new FraudCheckResult(true, "too many transaction in 60 seconds..limit exceeded");
		}
		
		if(isAmountSuspicious(amount,accountNo))
		{
			return new FraudCheckResult(true, "unusual transaction amount..exceds your 3x average");

		}
		
		if(balance.compareTo(BigDecimal.ZERO)>0	&& balanceCheck(balance,amount))
		{
			return new FraudCheckResult(true, "transaction exceds 90% of account balance");

		}	
		return new FraudCheckResult(true, null);
	}

	private boolean balanceCheck(BigDecimal balance, BigDecimal amount) {
		BigDecimal maxAllowed=balance.multiply(BigDecimal.valueOf(maxBalancePercentage));
		log.info(maxAllowed.toString()+"maxAllowed and the amount is :"+amount.toString());
		return amount.compareTo(maxAllowed)>0;
	}


	private boolean isAmountSuspicious(BigDecimal amount,String accountNo) {
		String avgKey="fraud-avgKey"+accountNo;
		String avgstr=redisTemplate.opsForValue().get(avgKey);
		 if(avgstr==null)
		 {
			 redisTemplate.opsForValue().set(avgKey, amount.toString());
			 return false;
		 }
		 BigDecimal avgAmount=new BigDecimal(avgstr.toString());
		 BigDecimal threshold=avgAmount.multiply(new BigDecimal(suspiciousAmountMultiplyer));
		 BigDecimal newAvgAmount=avgAmount.add(amount)
				 .divide(BigDecimal.valueOf(2),2,RoundingMode.HALF_UP);
		 redisTemplate.opsForValue().set(avgKey, newAvgAmount.toString());
		 return amount.compareTo(threshold)>0;		 
	}

	private boolean isVelocityExceeded(String accountNo) {
		String key="fraud-velocity"+accountNo;
		Long count=redisTemplate.opsForValue().increment(key);
		if(count!=null &&count==1)
		{
			redisTemplate.expire(key, 60,TimeUnit.SECONDS);
		} 
		return count!=null && count>minimumVelocity;
	}

}
