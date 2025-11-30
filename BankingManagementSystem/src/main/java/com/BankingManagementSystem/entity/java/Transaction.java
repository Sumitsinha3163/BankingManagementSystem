package com.BankingManagementSystem.entity.java;


import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public enum Type { DEPOSIT, WITHDRAWAL }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable=false)
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private Type type;

    @Column(nullable=false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(nullable=false, precision = 19, scale = 4)
    private BigDecimal balanceAfter;

    @Column(nullable=false)
    private Instant timestamp;

    public Transaction() {}

    public Transaction(Account account, Type type, BigDecimal amount, BigDecimal balanceAfter) {
        this.account = account;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = Instant.now();
    }
    public Long getId() { return id; }
    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }
    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public void setBalanceAfter(BigDecimal balanceAfter) { this.balanceAfter = balanceAfter; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
