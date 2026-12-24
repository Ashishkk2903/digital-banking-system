package com.banking.frauddetectionservice.client;

import java.math.BigDecimal;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
@FeignClient(name="account-service", url = "${account.service.url}")
public interface AccountServiceClient {
	@GetMapping("/api/v1/accounts/getBalance/{id}")
	public BigDecimal getBalance(@PathVariable String id);
	
	

}
