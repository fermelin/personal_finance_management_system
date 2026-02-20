package ru.vadim.finance.model;

import java.math.BigDecimal;
import java.util.*;

/**
 * Кошелёк пользователя: категории, бюджеты и операции.
 */
public class Wallet {
    public Set<String> categories = new TreeSet<>();
    public Map<String, BigDecimal> budgets = new TreeMap<>(); // бюджет по категории расходов
    public List<Transaction> transactions = new ArrayList<>();

    public Wallet() {}

    public void addCategory(String name) {
        categories.add(name);
    }

    public boolean hasCategory(String name) {
        return categories.contains(name);
    }

    public void setBudget(String category, BigDecimal amount) {
        budgets.put(category, amount);
    }
}
