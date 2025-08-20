package com.hdfc.minibank.enums;

import java.math.BigDecimal;

public enum AccountType {
    SAVINGS("Savings", new BigDecimal("0.045"), new BigDecimal("1000")),
    CURRENT("Current", BigDecimal.ZERO, BigDecimal.ZERO);

    private final String display;
    private final BigDecimal annualInterestRate;
    private final BigDecimal minBalance;

    AccountType(String display, BigDecimal annualInterestRate, BigDecimal minBalance) {
        this.display = display;
        this.annualInterestRate = annualInterestRate;
        this.minBalance = minBalance;
    }

    public String getDisplay() { return display; }
    public BigDecimal getAnnualInterestRate() { return annualInterestRate; }
    public BigDecimal getMinBalance() { return minBalance; }
}