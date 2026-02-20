package ru.vadim.finance.service;

import ru.vadim.finance.model.Transaction;
import ru.vadim.finance.model.TransactionType;
import ru.vadim.finance.model.Wallet;
import ru.vadim.finance.persistence.FileStore;
import ru.vadim.finance.persistence.WalletRepository;
import ru.vadim.finance.security.AuthService;
import ru.vadim.finance.util.InputValidator;
import ru.vadim.finance.util.Money;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * Основная бизнес-логика финансов.
 */
public final class FinanceService {

    private final AuthService auth;
    private final WalletRepository repo;

    private Wallet currentWallet;

    public FinanceService(FileStore store, AuthService auth) {
        this.auth = Objects.requireNonNull(auth);
        this.repo = new WalletRepository(Objects.requireNonNull(store));
    }

    /**
     * Загружает кошелёк для текущего пользователя после login.
     */
    public void loadWalletForCurrentUser() {
        currentWallet = repo.load(auth.currentLogin());
    }

    /**
     * Сохраняет кошелёк текущего пользователя (обычно при exit/logout).
     */
    public void saveWalletForCurrentUser() {
        ensureWalletLoaded();
        repo.save(auth.currentLogin(), currentWallet);
    }

    public void addCategory(String category) {
        ensureWalletLoaded();
        InputValidator.requireCategory(category);
        currentWallet.addCategory(category);
    }

    public void setBudget(String category, BigDecimal amount) {
        ensureWalletLoaded();
        InputValidator.requireCategory(category);
        Money.requirePositive(amount);
        ensureCategoryExists(category);
        currentWallet.setBudget(category, amount);
    }

    public List<String> addIncome(String category, BigDecimal amount, String comment) {
        ensureWalletLoaded();
        InputValidator.requireCategory(category);
        Money.requirePositive(amount);
        ensureCategoryExists(category);

        currentWallet.transactions.add(new Transaction(
                TransactionType.INCOME, category, amount, comment, Instant.now().toString()
        ));
        return checkWarnings(currentWallet, null);
    }

    public List<String> addExpense(String category, BigDecimal amount, String comment) {
        ensureWalletLoaded();
        InputValidator.requireCategory(category);
        Money.requirePositive(amount);
        ensureCategoryExists(category);

        currentWallet.transactions.add(new Transaction(
                TransactionType.EXPENSE, category, amount, comment, Instant.now().toString()
        ));
        return checkWarnings(currentWallet, category);
    }

    /**
     * Перевод между пользователями:
     * - у отправителя фиксируется расход,
     * - у получателя фиксируется доход.
     */
    public List<String> transfer(String toLogin, BigDecimal amount, String comment) {
        ensureWalletLoaded();
        InputValidator.requireLogin(toLogin);
        if (toLogin.equals(auth.currentLogin())) {
            throw new IllegalArgumentException("Нельзя переводить самому себе.");
        }
        Money.requirePositive(amount);

        // Проверим, что пользователь существует (по реестру).
        if (!auth.userExists(toLogin)) {
            throw new IllegalArgumentException("Получатель не найден: " + toLogin);
        }

        // Загрузим кошелёк получателя.
        Wallet receiver = repo.load(toLogin);

        // Категории для переводов создаём автоматически.
        String senderCategory = "Переводы";
        String receiverCategory = "Переводы";
        currentWallet.categories.add(senderCategory);
        receiver.categories.add(receiverCategory);

        currentWallet.transactions.add(new Transaction(
                TransactionType.EXPENSE,
                senderCategory,
                amount,
                commentOrDefault(comment, "Перевод пользователю " + toLogin),
                Instant.now().toString()
        ));

        receiver.transactions.add(new Transaction(
                TransactionType.INCOME,
                receiverCategory,
                amount,
                commentOrDefault(comment, "Перевод от пользователя " + auth.currentLogin()),
                Instant.now().toString()
        ));

        // Сохраняем оба кошелька.
        repo.save(auth.currentLogin(), currentWallet);
        repo.save(toLogin, receiver);

        // Предупреждения для отправителя.
        return checkWarnings(currentWallet, senderCategory);
    }

    public String statsText() {
        ensureWalletLoaded();
        return StatsFormatter.fullStats(currentWallet);
    }

    public String statsByCategoriesText(List<String> categories) {
        ensureWalletLoaded();
        return StatsFormatter.statsByCategories(currentWallet, categories);
    }

    private void ensureWalletLoaded() {
        if (currentWallet == null) {
            throw new IllegalStateException("Кошелёк не загружен. Выполните login.");
        }
    }

    private void ensureCategoryExists(String category) {
        if (!currentWallet.hasCategory(category)) {
            throw new IllegalArgumentException("Категория не найдена: " + category + ". Добавьте её командой add-category.");
        }
    }

    private static String commentOrDefault(String comment, String def) {
        return (comment == null || comment.isBlank()) ? def : comment;
    }

    private static List<String> checkWarnings(Wallet wallet, String lastExpenseCategory) {
        List<String> warnings = new ArrayList<>();

        BigDecimal totalIncome = StatsCalculator.total(wallet, TransactionType.INCOME);
        BigDecimal totalExpense = StatsCalculator.total(wallet, TransactionType.EXPENSE);

        if (totalExpense.compareTo(totalIncome) > 0) {
            warnings.add("⚠ Внимание: расходы превысили доходы. Баланс: " + Money.fmt(totalIncome.subtract(totalExpense)));
        }

        if (lastExpenseCategory != null) {
            BigDecimal budget = wallet.budgets.get(lastExpenseCategory);
            if (budget != null) {
                BigDecimal spent = StatsCalculator.totalByCategory(wallet, TransactionType.EXPENSE, lastExpenseCategory);
                BigDecimal remaining = budget.subtract(spent);
                if (remaining.compareTo(BigDecimal.ZERO) < 0) {
                    warnings.add("⚠ Перерасход бюджета по категории '" + lastExpenseCategory + "': " +
                            "лимит " + Money.fmt(budget) + ", остаток " + Money.fmt(remaining));
                }
            }
        }

        return warnings;
    }
}
