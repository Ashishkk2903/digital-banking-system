package com.banking.transactionservice.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.banking.transactionservice.dto.TransactionResponce;
import com.banking.transactionservice.dto.TransferRequest;
import com.banking.transactionservice.service.TransactionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
@RequestMapping("api/v1/transaction")
@RequiredArgsConstructor
public class TransactionController {
	private final TransactionService transactionService;
	@PostMapping("/transfer")
	public ResponseEntity<TransactionResponce> transfer(@Valid @RequestBody TransferRequest req)
	{
		return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.transfer(req));	
	}
	
	@GetMapping("/getTransaction/{id}")
	public ResponseEntity<TransactionResponce> getTransation(@PathVariable String id)
	{
		return ResponseEntity.status(HttpStatus.OK).body(transactionService.getTransaction(id));
	}
	
	@GetMapping("/getTransactionHistory/{id}")
	public ResponseEntity<List<TransactionResponce>> getTransactionHistory(@PathVariable String id)
	{
		return ResponseEntity.status(HttpStatus.OK).body(transactionService.getTransactionHistory(id));
	}
	
	@PostMapping("verify/{id}")
	public ResponseEntity<Object> verifyOtp(
			@PathVariable String id,
			@RequestParam String otp)
	{
		return ResponseEntity.status(HttpStatus.OK).body(transactionService.verifyOtp(id,otp));
	}
	
	
	

}
