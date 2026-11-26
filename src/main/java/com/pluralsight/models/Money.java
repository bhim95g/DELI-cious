package com.pluralsight.models;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Money helpers. Prices use BigDecimal so totals never pick up floating-point rounding errors. */
public final class Money {
    private Money() { }

    public static String format(BigDecimal amount) {
        return "$" + amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
