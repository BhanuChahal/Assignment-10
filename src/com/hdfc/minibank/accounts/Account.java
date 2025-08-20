package com.hdfc.minibank.accounts;

import com.hdfc.minibank.Transaction;
import com.hdfc.minibank.enums.AccountType;
import com.hdfc.minibank.enums.TransactionType;
import com.hdfc.minibank.exceptions.InsufficientBalanceException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Account {
    private final String accountNo;       // e.g., ACC1001
    private final String customerId;      // owner
    private final AccountType type;
    protected BigDecimal balance;
    protected final List<Transaction> transactions = new ArrayList<>();

    protected Account(String accountNo, String customerId, AccountType type, BigDecimal initialBalance) {
        this.accountNo = accountNo;
        this.customerId = customerId;
        this.type = type;
        this.balance = initialBalance == null ? BigDecimal.ZERO : initialBalance;
    }

    public String getAccountNo() { return accountNo; }
    public String getCustomerId() { return customerId; }
    public AccountType getType() { return type; }
    public BigDecimal getBalance() { return balance; }
    public List<Transaction> getTransactions() { return transactions; }

    // thread-safe operations
    public synchronized void deposit(BigDecimal amount) {
        Objects.requireNonNull(amount);
        if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be > 0");
        balance = balance.add(amount);
        transactions.add(new Transaction(txId(), accountNo, TransactionType.DEPOSIT, amount, LocalDateTime.now(), null));
    }

    public synchronized void withdraw(BigDecimal amount) throws InsufficientBalanceException {
        Objects.requireNonNull(amount);
        if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be > 0");
        if (!canWithdraw(amount)) {
            throw new InsufficientBalanceException("Insufficient balance / min balance rule failed");
        }
        balance = balance.subtract(amount);
        transactions.add(new Transaction(txId(), accountNo, TransactionType.WITHDRAWAL, amount, LocalDateTime.now(), null));
    }

    protected String txId() {
        return "TX-" + System.nanoTime();
    }

    // hooks for polymorphism
    public abstract boolean canWithdraw(BigDecimal amount);
    public abstract BigDecimal calculateInterest(); // simple annual interest based on balance

    @Override public String toString() {
        return type.getDisplay() + " Account: " + accountNo + ", Balance: " + balance;
    }
}