package com.banking.transactionservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.banking.transactionservice.entity.Transaction;
@Repository
public interface TransationRepostitory extends JpaRepository<Transaction, String> {
	List<Transaction> findBySenderAccountNoOrderByCreatedAtDesc(String id);
}
