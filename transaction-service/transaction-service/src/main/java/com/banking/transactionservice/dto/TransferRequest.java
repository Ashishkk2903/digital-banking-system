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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class TransferRequest {
    @NotBlank(message ="sender account no is required")
	private String senderAccountNo;
    @NotBlank(message ="receiver account no is required")
	private String receiverAccountNo;
    @NotNull(message = "amount is required")
    @Positive(message = "amount must be positive")
	private BigDecimal amount;
	private String Description;

}
