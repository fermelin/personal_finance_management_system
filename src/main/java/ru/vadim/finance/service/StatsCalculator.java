package ru.vadim.finance.service;

import ru.vadim.finance.model.Transaction;
import ru.vadim.finance.model.TransactionType;
import ru.vadim.finance.model.Wallet;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Методы подсчёта доходов/расходов.
 */
public final class StatsCalculator {

    private StatsCalculator() {}

    public static BigDecimal total(Wallet wallet, TransactionType type) {
        return wallet.transactions.stream()
                .filter(t -> t.type == type)
                .map(t -> t.amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static BigDecimal totalByCategory(Wallet wallet, TransactionType type, String category) {
        return wallet.transactions.stream()
                .filter(t -> t.type == type && category.equals(t.category))
                .map(t -> t.amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static Map<String, BigDecimal> totalsByCategory(Wallet wallet, TransactionType type) {
        Map<String, BigDecimal> map = new TreeMap<>();
        for (Transaction t : wallet.transactions) {
            if (t.type != type) continue;
            map.put(t.category, map.getOrDefault(t.category, BigDecimal.ZERO).add(t.amount));
        }
        return map;
    }

    public static BigDecimal totalByCategories(Wallet wallet, TransactionType type, List<String> categories) {
        return wallet.transactions.stream()
                .filter(t -> t.type == type && categories.contains(t.category))
                .map(t -> t.amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
