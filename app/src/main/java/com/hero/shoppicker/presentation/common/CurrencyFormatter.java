package com.hero.shoppicker.presentation.common;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Formats monetary BigDecimal values in Indonesian Rupiah without floating-point precision loss.
 */
public final class CurrencyFormatter {
    private static final Locale LOCALE_ID = Locale.forLanguageTag("in-ID");

    private CurrencyFormatter() {
    }

    public static String formatRupiah(BigDecimal amount) {
        BigDecimal safe = amount == null ? BigDecimal.ZERO : amount;
        NumberFormat formatter = NumberFormat.getNumberInstance(LOCALE_ID);
        formatter.setMaximumFractionDigits(0);
        formatter.setMinimumFractionDigits(0);
        return "Rp" + formatter.format(safe);
    }
}
