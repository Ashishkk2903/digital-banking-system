package com.banking.account_service.controller;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.banking.account_service.dto.AccountResponce;
import com.banking.account_service.dto.CreateAccountReq;
import com.banking.account_service.service.AccountService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Slf4j
public class AccountController {
	
	private final   AccountService accountService;
	@PostMapping("/createAcc")
	public ResponseEntity<AccountResponce> createAccount(@RequestBody CreateAccountReq req)
	{
		return ResponseEntity.status(HttpStatus.OK).body(accountService.createAcc(req));
	}
	
	@GetMapping("/getAcc/{id}")
	public ResponseEntity<AccountResponce> getAccountNo(@PathVariable String id)
	{
		return ResponseEntity.status(HttpStatus.OK).body(accountService.getAcc(id));
	}
	
	@GetMapping("/getBalance/{id}")
	public ResponseEntity<BigDecimal> getBalance(@PathVariable String id)
	{
		return ResponseEntity.status(HttpStatus.OK).body(accountService.getBalance(id));
	}
	
	@PutMapping("/blockAcc/{id}")
	public ResponseEntity<String> blockAcc(@PathVariable String id)
	{
		return ResponseEntity.status(HttpStatus.OK).body(accountService.blockAcc(id));
	}
	
	@PutMapping("/deductBalance/{id}")
	public ResponseEntity<String>deductBalance(@RequestParam BigDecimal amount,
			@PathVariable String id)
	{
		return ResponseEntity.status(HttpStatus.OK).body(accountService.deductbal(id,amount));
	}
	
	
	@PutMapping("/creaditBalance/{id}")
	public ResponseEntity<String>creditBalance(@RequestParam BigDecimal amount,
			@PathVariable String id)
	{
		return ResponseEntity.status(HttpStatus.OK).body(accountService.creditBalance(id,amount));
	}
	
	

}
