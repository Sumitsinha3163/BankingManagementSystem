package com.BankingManagementSystem.dto;

import java.math.BigDecimal;

public class AccountCreateRequest {
    private String ownerName;
    private BigDecimal initialDeposit;

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public BigDecimal getInitialDeposit() { return initialDeposit; }
    public void setInitialDeposit(BigDecimal initialDeposit) { this.initialDeposit = initialDeposit; }
}