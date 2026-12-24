package com.banking.account_service.service;



import java.math.BigDecimal;
import java.security.SecureRandom;

import org.springframework.stereotype.Service;

import com.banking.account_service.dto.AccountResponce;
import com.banking.account_service.dto.CreateAccountReq;
import com.banking.account_service.entity.Account;
import com.banking.account_service.entity.AccountStatus;
import com.banking.account_service.entity.AccountType;
import com.banking.account_service.globalexception.AccountAlreadyExistsException;
import com.banking.account_service.repository.AccountRepository;

import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountService {
	
	private final AccountRepository accountRepository;
	private final SecureRandom random = new SecureRandom();

	public AccountResponce createAcc(CreateAccountReq req) {
		if(accountRepository.existsByEmail(req.getEmail()))
			{
			throw new  AccountAlreadyExistsException("account with these email  is alredy exist");
			};
			
			Account acc=Account.builder()
					.accountHoldername(req.getAccountHolderName())
					.email(req.getEmail())
					.accountNumber(generateAccNo())
					.acccountType(AccountType.CURRENT)
					.accountStatus(AccountStatus.ACTIVE)
					.phone(req.getPhone())
					.balance(req.getIntialDeposit())
					.dailyTransactionLimit(AccountType.CURRENT==req.getAccountType()?
							new BigDecimal(1000):new BigDecimal(500))
					.build();
			
			Account savedAcc=accountRepository.save(acc);
		return mapToAccResponce(savedAcc);
	}
	
	private AccountResponce mapToAccResponce(Account acc) {

	    AccountResponce res = new AccountResponce();

	    res.setId(acc.getId());
	    res.setAccountNumber(acc.getAccountNumber());
	    res.setAccountHoldername(acc.getAccountHoldername());
	    res.setEmail(acc.getEmail());
	    res.setPhone(acc.getPhone());
	    res.setAcccountType(acc.getAcccountType());
	    res.setAccountStatus(acc.getAccountStatus());
	    res.setBalance(acc.getBalance());
	    res.setDailyTransactionLimit(acc.getDailyTransactionLimit());
	    res.setCreatedAt(acc.getCreatedAt());

	    return res;
	}

	private String generateAccNo() {
		String accountNo;
		do{
			long number=random.nextLong(1000000000000l);
			accountNo=String.format("%012d", number);
		}while(accountRepository.existsByaccountNumber(accountNo));
		return accountNo;
	}

	public AccountResponce getAcc(String id) {
		Account Acc=accountRepository.findByAccountNumber(id)
				.orElseThrow(()->new RuntimeException("Account not found"));
		 return mapToAccResponce(Acc);
	}

	public BigDecimal getBalance(String id) {
		Account Acc=accountRepository.findByAccountNumber(id)
				.orElseThrow(()->new RuntimeException("Account not found"));
		 return Acc.getBalance();
	}

	public String blockAcc(String id) {
		Account Acc=accountRepository.findByAccountNumber(id)
				.orElseThrow(()->new RuntimeException("Account not found"));
		Acc.setAccountStatus(AccountStatus.BLOCKED);
		accountRepository.save(Acc);
		log.info("account blocked",id);
		return id+" account no is status is Blocked";
	}

	public String deductbal(String id, BigDecimal amount) {
		Account acc=accountRepository.findByAccountNumber(id)
				.orElseThrow(()->new RuntimeException("Account not found"));
		if(acc.getAccountStatus()!=AccountStatus.ACTIVE)
		{
			throw  new RuntimeException("the account is not active enable to deduct amount");
		}
		
		if(acc.getBalance().compareTo(amount)<0)
		{
			throw  new RuntimeException("Not enough balance in the account "+ id);
		}
		acc.setBalance(acc.getBalance().subtract(amount));
		accountRepository.save(acc);
		return amount+" deducted succesfully from accountno " + id;
	}

	public String creditBalance(String id, BigDecimal amount) {
		Account acc=accountRepository.findByAccountNumber(id)
				.orElseThrow(()->new RuntimeException("Account not found"));
		if(acc.getAccountStatus()!=AccountStatus.ACTIVE)
		{
			throw new RuntimeException("the account is not active enable to credit amount");
		}
		acc.setBalance(acc.getBalance().add(amount));
		accountRepository.save(acc);
		return amount+" credited succesfully to accountno " + id;
	}
	
	
	

}
