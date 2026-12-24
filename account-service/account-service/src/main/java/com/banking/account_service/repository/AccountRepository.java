package com.banking.account_service.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.banking.account_service.dto.CreateAccountReq;
import com.banking.account_service.entity.Account;

@Repository
public interface AccountRepository extends JpaRepository<Account, String>{

	boolean existsByEmail(String email);

	boolean existsByaccountNumber(String accountNo);

	Optional<Account> findByAccountNumber(String id);

}
