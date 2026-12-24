package com.banking.transactionservice.event;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
public class TransactionInitiatedEvent {
	private String transactionId;
	private String senderAccountNo;
	private String receiverAccountNo;
	private BigDecimal amount;
	private String description;

}
