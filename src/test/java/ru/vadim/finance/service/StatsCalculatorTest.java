package ru.vadim.finance.service;

import org.junit.jupiter.api.Test;
import ru.vadim.finance.model.Transaction;
import ru.vadim.finance.model.TransactionType;
import ru.vadim.finance.model.Wallet;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatsCalculatorTest {

    @Test
    void shouldCalculateTotals() {
        Wallet w = new Wallet();
        w.categories.add("Еда");
        w.transactions.add(new Transaction(TransactionType.INCOME, "Еда", new BigDecimal("100.00"), null, "now"));
        w.transactions.add(new Transaction(TransactionType.EXPENSE, "Еда", new BigDecimal("40.00"), null, "now"));

        assertEquals(new BigDecimal("100.00"), StatsCalculator.total(w, TransactionType.INCOME));
        assertEquals(new BigDecimal("40.00"), StatsCalculator.total(w, TransactionType.EXPENSE));
    }
}
