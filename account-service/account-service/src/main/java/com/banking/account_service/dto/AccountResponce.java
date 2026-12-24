package com.banking.account_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.banking.account_service.entity.AccountStatus;
import com.banking.account_service.entity.AccountType;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponce {
	

	private String id;
	private String accountNumber;
	private String accountHoldername;
	private String email;
	private String phone;
	private AccountType acccountType;
	private AccountStatus accountStatus;
	private BigDecimal balance;
	private BigDecimal dailyTransactionLimit;
	private LocalDateTime createdAt;

}
