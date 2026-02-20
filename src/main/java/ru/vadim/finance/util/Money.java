package ru.vadim.finance.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * Денежные утилиты.
 */
public final class Money {

    private static final DecimalFormat FMT = new DecimalFormat("#,##0.00");

    private Money() {}

    public static BigDecimal scale(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }

    public static void requirePositive(BigDecimal v) {
        if (v == null || v.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть больше 0.");
        }
    }

    public static String fmt(BigDecimal v) {
        if (v == null) return "0.00";
        return FMT.format(v);
    }
}
