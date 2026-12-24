package com.banking.frauddetectionservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FraudCheckResult {
	private boolean fraud;
	private String reason;

}
