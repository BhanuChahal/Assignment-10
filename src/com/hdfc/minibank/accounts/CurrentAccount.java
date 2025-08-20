package com.hdfc.minibank.accounts;

import com.hdfc.minibank.enums.AccountType;

import java.math.BigDecimal;

public class CurrentAccount extends Account {
    public CurrentAccount(String accountNo, String customerId, BigDecimal initialBalance) {
        super(accountNo, customerId, AccountType.CURRENT, initialBalance);
    }

    @Override
    public boolean canWithdraw(BigDecimal amount) {
        // no min balance constraint, just non-negative after withdrawal
        return balance.subtract(amount).signum() >= 0;
    }

    @Override
    public BigDecimal calculateInterest() {
        return BigDecimal.ZERO;
    }
}