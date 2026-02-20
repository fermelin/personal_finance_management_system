package ru.vadim.finance.model;

import java.math.BigDecimal;

/**
 * Доход/расход пользователя.
 */
public class Transaction {
    public TransactionType type;
    public String category;
    public BigDecimal amount;
    public String comment;
    public String createdAtIso;

    public Transaction() {}

    public Transaction(TransactionType type, String category, BigDecimal amount, String comment, String createdAtIso) {
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.comment = comment;
        this.createdAtIso = createdAtIso;
    }
}
