package com.banking.account_service.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Test {
	
	@GetMapping("/api")
	public String getStart()
	{
		return "application is up";
	}

}
