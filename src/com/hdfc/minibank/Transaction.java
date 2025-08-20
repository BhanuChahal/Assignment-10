package com.hdfc.minibank;

import com.hdfc.minibank.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class Transaction {
    private final String id;
    private final String accountNo;
    private final TransactionType type;
    private final BigDecimal amount;
    private final LocalDateTime timestamp;
    private final String description;

    public Transaction(String id, String accountNo, TransactionType type,
                       BigDecimal amount, LocalDateTime timestamp, String description) {
        this.id = id;
        this.accountNo = accountNo;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.description = description;
    }

    public String getId() { return id; }
    public String getAccountNo() { return accountNo; }
    public TransactionType getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getDescription() { return description; }

    @Override public String toString() {
        return type.getDisplay() + " - " + amount + " at " + timestamp + (description == null ? "" : " (" + description + ")");
    }
    @Override public boolean equals(Object o) { return o instanceof Transaction && Objects.equals(id, ((Transaction)o).id); }
    @Override public int hashCode() { return Objects.hash(id); }
}