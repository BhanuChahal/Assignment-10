package com.hdfc.minibank.enums;

public enum TransactionType {
    DEPOSIT("Deposit"),
    WITHDRAWAL("Withdrawal"),
    TRANSFER_IN("Transfer In"),
    TRANSFER_OUT("Transfer Out");

    private final String display;

    TransactionType(String display) { this.display = display; }
    public String getDisplay() { return display; }
}