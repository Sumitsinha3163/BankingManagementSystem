package com.BankingManagementSystem.repository.java;

import com.BankingManagementSystem.entity.java.Transaction;
import com.BankingManagementSystem.entity.java.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountOrderByTimestampDesc(Account account);
}
