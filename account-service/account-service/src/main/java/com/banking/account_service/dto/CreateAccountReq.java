package com.banking.account_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.banking.account_service.entity.AccountStatus;
import com.banking.account_service.entity.AccountType;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccountReq {
	@NotBlank(message = "account holder name is required")
	private String accountHolderName;
	
	@NotBlank(message = "email is required")
	@Email(message = "enter valid email")
	private String  email;
	@NotBlank(message = "phone is required")
	private String phone;
	
	@NotNull(message = "account type is required")
	private AccountType accountType;
    @NotNull(message = "Initial balance is required")
    @Positive(message = "initial baalnce should be positive")
	private BigDecimal intialDeposit;


}
