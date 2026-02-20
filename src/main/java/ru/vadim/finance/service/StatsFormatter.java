package ru.vadim.finance.service;

import ru.vadim.finance.model.TransactionType;
import ru.vadim.finance.model.Wallet;
import ru.vadim.finance.util.Money;

import java.math.BigDecimal;
import java.util.*;

/**
 * Форматирование статистики в текст.
 */
public final class StatsFormatter {

    private StatsFormatter() {}

    public static String fullStats(Wallet wallet) {
        BigDecimal income = StatsCalculator.total(wallet, TransactionType.INCOME);
        BigDecimal expense = StatsCalculator.total(wallet, TransactionType.EXPENSE);

        Map<String, BigDecimal> incomeByCat = StatsCalculator.totalsByCategory(wallet, TransactionType.INCOME);
        Map<String, BigDecimal> expenseByCat = StatsCalculator.totalsByCategory(wallet, TransactionType.EXPENSE);

        StringBuilder sb = new StringBuilder();
        sb.append("Общий доход: ").append(Money.fmt(income)).append('\n');
        sb.append("Доходы по категориям:\n");
        if (incomeByCat.isEmpty()) sb.append("  (нет)\n");
        incomeByCat.forEach((k, v) -> sb.append("  ").append(k).append(": ").append(Money.fmt(v)).append('\n'));

        sb.append("Общие расходы: ").append(Money.fmt(expense)).append('\n');
        sb.append("Расходы по категориям:\n");
        if (expenseByCat.isEmpty()) sb.append("  (нет)\n");
        expenseByCat.forEach((k, v) -> sb.append("  ").append(k).append(": ").append(Money.fmt(v)).append('\n'));

        sb.append("Бюджеты по категориям:\n");
        if (wallet.budgets.isEmpty()) sb.append("  (не установлены)\n");
        for (var e : wallet.budgets.entrySet()) {
            String cat = e.getKey();
            BigDecimal budget = e.getValue();
            BigDecimal spent = StatsCalculator.totalByCategory(wallet, TransactionType.EXPENSE, cat);
            BigDecimal remaining = budget.subtract(spent);
            sb.append("  ").append(cat)
                    .append(": ").append(Money.fmt(budget))
                    .append(", Оставшийся бюджет: ").append(Money.fmt(remaining))
                    .append('\n');
        }

        BigDecimal balance = income.subtract(expense);
        sb.append("Баланс: ").append(Money.fmt(balance)).append('\n');
        return sb.toString();
    }

    public static String statsByCategories(Wallet wallet, List<String> categories) {
        List<String> notFound = new ArrayList<>();
        for (String c : categories) {
            if (!wallet.categories.contains(c)) notFound.add(c);
        }
        StringBuilder sb = new StringBuilder();
        if (!notFound.isEmpty()) {
            sb.append("⚠ Категории не найдены: ").append(String.join(", ", notFound)).append('\n');
        }

        BigDecimal income = StatsCalculator.totalByCategories(wallet, TransactionType.INCOME, categories);
        BigDecimal expense = StatsCalculator.totalByCategories(wallet, TransactionType.EXPENSE, categories);

        sb.append("Категории: ").append(String.join(", ", categories)).append('\n');
        sb.append("Доходы: ").append(Money.fmt(income)).append('\n');
        sb.append("Расходы: ").append(Money.fmt(expense)).append('\n');
        sb.append("Баланс: ").append(Money.fmt(income.subtract(expense))).append('\n');
        return sb.toString();
    }
}
