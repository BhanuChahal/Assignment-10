package com.hdfc.minibank.accounts;

import com.hdfc.minibank.enums.AccountType;

import java.math.BigDecimal;

public class SavingsAccount extends Account {
    public SavingsAccount(String accountNo, String customerId, BigDecimal initialBalance) {
        super(accountNo, customerId, AccountType.SAVINGS, initialBalance);
    }

    @Override
    public boolean canWithdraw(BigDecimal amount) {
        // must keep min balance
        BigDecimal remaining = balance.subtract(amount);
        return remaining.compareTo(getType().getMinBalance()) >= 0;
    }

    @Override
    public BigDecimal calculateInterest() {
        return balance.multiply(getType().getAnnualInterestRate()).setScale(2, BigDecimal.ROUND_HALF_UP);
    }
}