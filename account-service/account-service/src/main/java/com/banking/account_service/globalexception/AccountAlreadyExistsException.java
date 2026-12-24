package com.banking.account_service.globalexception;



public class AccountAlreadyExistsException extends RuntimeException{
	
	public AccountAlreadyExistsException(String msg)
	{
		super(msg);
	}

}
