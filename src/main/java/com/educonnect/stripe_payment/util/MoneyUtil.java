package com.educonnect.stripe_payment.util;

import java.util.Set;

public final class MoneyUtil {
    private static final Set<String> ZERO_DECIMAL = Set.of("BIF","CLP","DJF","GNF","JPY","KMF","KRW","MGA","PYG","RWF","UGX","VND","VUV","XAF","XOF","XPF");

    private MoneyUtil() {}

    public static long toMinorUnits(Double amount, String currency) {
        if (amount == null) throw new IllegalArgumentException("amount is required");
        if (currency == null) throw new IllegalArgumentException("currency is required");
        String cur = currency.toUpperCase();
        if (ZERO_DECIMAL.contains(cur)) {
            return Math.round(amount); // e.g., JPY 500
        }
        return Math.round(amount * 100); // e.g., USD/INR 10.50 → 1050
    }
}
