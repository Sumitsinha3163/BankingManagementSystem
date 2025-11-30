package com.BankingManagementSystem.Controller.java;

import com.BankingManagementSystem.dto.AccountCreateRequest;
import com.BankingManagementSystem.dto.AccountResponse;
import com.BankingManagementSystem.dto.MoneyRequest;
import com.BankingManagementSystem.entity.java.Account;
import com.BankingManagementSystem.entity.java.Transaction;
import com.BankingManagementSystem.Service.java.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @PostMapping
    public AccountResponse createAccount(@RequestBody AccountCreateRequest req) {
        Account acc = accountService.createAccount(req.getOwnerName(), req.getInitialDeposit());
        return new AccountResponse(acc.getId(), acc.getAccountNumber(), acc.getOwnerName(), acc.getBalance());
    }

    @GetMapping("/{id}")
    public AccountResponse getAccount(@PathVariable Long id) {
        Account acc = accountService.findById(id);
        return new AccountResponse(acc.getId(), acc.getAccountNumber(), acc.getOwnerName(), acc.getBalance());
    }

    @GetMapping("/{id}/balance")
    public BigDecimal getBalance(@PathVariable Long id) {
        return accountService.getBalance(id);
    }

    @PostMapping("/{id}/deposit")
    public Transaction deposit(@PathVariable Long id, @RequestBody MoneyRequest req) {
        return accountService.deposit(id, req.getAmount());
    }

    @PostMapping("/{id}/withdraw")
    public Transaction withdraw(@PathVariable Long id, @RequestBody MoneyRequest req) {
        return accountService.withdraw(id, req.getAmount());
    }

    @GetMapping("/{id}/transactions")
    public List<Transaction> getTransactions(@PathVariable Long id) {
        return accountService.getTransactions(id);
    }
}