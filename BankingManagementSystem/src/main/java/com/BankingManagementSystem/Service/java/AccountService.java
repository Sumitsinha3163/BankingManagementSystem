package com.BankingManagementSystem.Service.java;

import com.BankingManagementSystem.entity.java.Account;
import com.BankingManagementSystem.entity.java.Transaction;
import com.BankingManagementSystem.repository.java.AccountRepository;
import com.BankingManagementSystem.repository.java.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Autowired
    public AccountService(AccountRepository accountRepository,
                          TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    private String generateAccountNumber() {
        // simple unique account number - you can replace with better scheme
        return "ACCT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public Account createAccount(String ownerName, BigDecimal initialDeposit) {
        if (initialDeposit == null) initialDeposit = BigDecimal.ZERO;
        if (initialDeposit.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Initial deposit cannot be negative");
        }
        String accountNumber;
        do {
            accountNumber = generateAccountNumber();
        } while (accountRepository.existsByAccountNumber(accountNumber));

        Account account = new Account(accountNumber, ownerName, initialDeposit);
        account = accountRepository.save(account);

        if (initialDeposit.compareTo(BigDecimal.ZERO) > 0) {
            Transaction tx = new Transaction(account, Transaction.Type.DEPOSIT, initialDeposit, initialDeposit);
            tx.setAccount(account);
            transactionRepository.save(tx);
            account.applyTransaction(tx);
            accountRepository.save(account);
        }
        return account;
    }

    public Account findById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    public Account findByAccountNumber(String accNo) {
        return accountRepository.findByAccountNumber(accNo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    public BigDecimal getBalance(Long id) {
        return findById(id).getBalance();
    }

    @Transactional
    public Transaction deposit(Long accountId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Deposit amount must be positive");
        }
        Account acc = findById(accountId);

        BigDecimal newBalance = acc.getBalance().add(amount);
        Transaction tx = new Transaction(acc, Transaction.Type.DEPOSIT, amount, newBalance);
        tx.setAccount(acc);
        transactionRepository.save(tx);

        acc.applyTransaction(tx);
        accountRepository.save(acc);
        return tx;
    }

    @Transactional
    public Transaction withdraw(Long accountId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Withdrawal amount must be positive");
        }
        Account acc = findById(accountId);

        if (acc.getBalance().compareTo(amount) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance");
        }

        BigDecimal newBalance = acc.getBalance().subtract(amount);
        Transaction tx = new Transaction(acc, Transaction.Type.WITHDRAWAL, amount, newBalance);
        tx.setAccount(acc);
        transactionRepository.save(tx);

        acc.applyTransaction(tx);
        accountRepository.save(acc);
        return tx;
    }

    public List<Transaction> getTransactions(Long accountId) {
        Account acc = findById(accountId);
        return transactionRepository.findByAccountOrderByTimestampDesc(acc);
    }
}