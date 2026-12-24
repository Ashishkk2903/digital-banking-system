package com.banking.transactionservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.banking.transactionservice.entity.TransactionStatus;
import com.banking.transactionservice.entity.TransactionType;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@Builder
public class TransactionResponce {
	private String senderAccountNo;
	private String receiverAccountNo;
	private BigDecimal amount;

	private TransactionType type;


	private TransactionStatus status;
	private String Description;
	private String failureReason;
	private String referenceNo;

	private LocalDateTime createdAt;
	private LocalDateTime completedt;

}
