package com.banking.transactionservice.client;

import java.math.BigDecimal;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
@FeignClient(name="account-service",url="${account.service.url}")
public interface AccountServiceClient {
	@PutMapping("/api/v1/accounts/deductBalance/{id}")
	String deductBalance(@RequestParam BigDecimal amount,
			@PathVariable String id);
	@PutMapping("/api/v1/accounts/creaditBalance/{id}")
	String creditBalance(@RequestParam BigDecimal amount,
			@PathVariable String id);
}
