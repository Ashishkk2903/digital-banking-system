package com.banking.paymentservice.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.paymentservice.dto.CreatePaymentRequest;
import com.banking.paymentservice.dto.PaymentResponce;
import com.banking.paymentservice.service.PaymentService;
import com.razorpay.RazorpayException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/payments")
@Slf4j
@RequiredArgsConstructor
public class PaymentController {
	private final PaymentService paymentService;
	@PostMapping("/createOrder")
	public ResponseEntity<PaymentResponce> createPaymentOrder(@Valid @RequestBody CreatePaymentRequest createPaymentRequest) throws RazorpayException
	{
		return ResponseEntity.status(HttpStatus.OK).body(paymentService.createPaymentOrder(createPaymentRequest));
	}
	
	
	@PostMapping("/webhook")
	public ResponseEntity<String> handleWebHook(@RequestBody Map<String,Object> payload)
	{
		paymentService.handleWebhook(payload);
		return ResponseEntity.status(HttpStatus.OK).body("webhook processed");
	}
	
	

}
