package com.banking.notificationservice.service;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class NotificationService {
	@KafkaListener(topics="transaction.otp.generated", groupId = "notification-service-group")
	public void consumeOtpGenerated(@Payload Map<String, Object> payload)
	{
		        try {
		 
		            String accountNumber = (String) payload.get("accountNo");
		            String otp = (String) payload.get("otp");
		            String transactionId = (String) payload.get("transactionId");
		            String amount = payload.get("amount").toString();
		            String reason = (String) payload.get("reason");
		         	log.info("transaction.otp.generated called "+otp.toString());

		            sendAlert(accountNumber,
		                "TRANSACTION VERIFICATION REQUIRED",
		                String.format(
		                    "Suspicious activity detected on your account. "+
		                    "Reason: %s "+
		                    "A transaction of %s is pending verification. "+
		                    "Your OTP is: %s. Valid for 5 minutes. "+
		                    "If this wasn't you - ignore this message.",reason,transactionId,otp
		                )
		            );
		        }
		        catch(Exception e){
		            log.error("er" + e.getMessage());
		        }
	}
	@KafkaListener(topics = "transaction.completed", groupId = "notification-service-group")
	public void consumeTransactionCompleted(@Payload Map<String, Object>payload)
	{
		try {
			String senderAccountNo=(String) payload.get("senderAccountNo");
			String receiverAccountNo=(String) payload.get("receiverAccountNo");
			BigDecimal amount = new BigDecimal(
				    payload.get("amount").toString()
					);;
			sendAlert(senderAccountNo, "DEBIT_ALERT", 
					String.format("%s debited from account %s", amount.toString(),senderAccountNo));
			sendAlert(receiverAccountNo, "CREDIT_ALERT", 
					String.format("%s credited from account %s", amount.toString(),receiverAccountNo));
		}catch(Exception ex)
		{
			   log.error("Error consuming transaction.completed event", ex);
		}
	}
	
	@KafkaListener(topics = "fraud.detected", groupId = "notification-service-group")
	public void consumeFraudDetected(@Payload Map<String, Object>payload)
	{
		try {
			String senderAccountNo=(String) payload.get("senderAccountNumber");
			String reason=(String) payload.get("reason");
			sendAlert(senderAccountNo, "SUSPICIOUS ACTIVITY DETECTED", 
					String.format("Your account %s has been blocked for reason :%s",
							senderAccountNo,reason));
		}catch(Exception ex)
		{
			log.error(ex.getMessage());
		}
	}
	
	@KafkaListener(topics = "transaction.refunded", groupId = "notification-service-group")
	public void consumeRefundTransaction(@Payload Map<String, Object>payload)
	{
		try {
			String senderAccountNumber=(String) payload.get("senderAccountNumber");
			BigDecimal amount = new BigDecimal(
				    payload.get("amount").toString()
					);;
			String reason=(String) payload.get("reason");
			sendAlert(senderAccountNumber, "REFUND PROCESSED", 
					String.format("Your transactin of  %s has been cancled and %s"
							+ "has been refunded to acccount."
							+ "transaction cancled due to: %s",
							senderAccountNumber,amount.toString(),reason));
		}catch(Exception ex)
		{
			log.error(ex.getMessage());
		}
	}
	
	@KafkaListener(topics = "payment.completed", groupId = "notification-service-group")
	public void consumePaymentCompleted(@Payload Map<String, Object>payload)
	{
		try {
			String accountNumber=(String) payload.get("accountNumber");
			BigDecimal amount = new BigDecimal(
				    payload.get("amount").toString()
					);;
			sendAlert(accountNumber, "PAYMENT SUCCESSFUL", 
					String.format("Payment of  %s completed"
							+ "RAZORPAY  id: %s",
							accountNumber,payload.get("razorpayPaymentId")));
		}catch(Exception ex)
		{
			log.error(ex.getMessage());
		}
	}
	
	@KafkaListener(topics = "payment.failed", groupId = "notification-service-group")
	public void consumePaymentFailed(@Payload Map<String, Object>payload)
	{
		try {
			String accountNumber=(String) payload.get("accountNumber");
			String amount=(String) payload.get("amount");
			sendAlert(accountNumber, "PAYMENT FAILED", 
					String.format("Payment of  %s failed"
							+ "please try again or contact support.",
							accountNumber));
		}catch(Exception ex)
		{
			log.error(ex.getMessage());
		}
	}


	private void sendAlert(String accountNumber, String subject, String msg) {
		 log.info("========================================");
		    log.info("        NOTIFICATION ALERT");
		    log.info("========================================");
		    log.info("Account Number : {}", accountNumber);
		    log.info("Subject        : {}", subject);
		    log.info("Message        : {}", msg);
		    log.info("========================================");
		
	}

	
	
	

}
