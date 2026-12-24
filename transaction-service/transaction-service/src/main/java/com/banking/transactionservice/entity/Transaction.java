package com.banking.transactionservice.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name="transaction")
@Builder
public class Transaction {
	@Id
	@GeneratedValue(strategy =  GenerationType.UUID)
	private String id;
	@Column(nullable = false)
	private String senderAccountNo;
	@Column(nullable = false)
	private String receiverAccountNo;
	@Column(nullable = false , precision = 10,scale = 2)
	private BigDecimal amount;
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TransactionType type;
	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private TransactionStatus status;
	private String Description;
	private String failureReason;
	private String referenceNo;
	@CreationTimestamp
	private LocalDateTime createdAt;
	private LocalDateTime completedt;

}
