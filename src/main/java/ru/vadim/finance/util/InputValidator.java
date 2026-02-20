package ru.vadim.finance.util;

import java.math.BigDecimal;

/**
 * Валидация пользовательского ввода.
 */
public final class InputValidator {

    private InputValidator() {}

    public static void requireArgs(java.util.List<String> args, int min, String usage) {
        if (args.size() < min) {
            throw new IllegalArgumentException("Недостаточно аргументов. Пример: " + usage);
        }
    }

    public static void requireLogin(String login) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Логин не может быть пустым.");
        }
        if (!login.matches("[a-zA-Z0-9._-]{3,32}")) {
            throw new IllegalArgumentException("Логин должен быть 3-32 символа и содержать только буквы/цифры/._-");
        }
    }

    public static void requirePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Пароль не может быть пустым.");
        }
        if (password.length() < 4) {
            throw new IllegalArgumentException("Пароль слишком короткий (минимум 4 символа).");
        }
    }

    public static void requireCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Категория не может быть пустой.");
        }
        if (category.length() > 64) {
            throw new IllegalArgumentException("Категория слишком длинная (максимум 64 символа).");
        }
    }

    public static BigDecimal parseMoney(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Сумма не задана.");
        }
        try {
            BigDecimal v = new BigDecimal(raw.replace(',', '.'));
            v = Money.scale(v);
            if (v.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Сумма должна быть больше 0.");
            }
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректная сумма: " + raw);
        }
    }
}
