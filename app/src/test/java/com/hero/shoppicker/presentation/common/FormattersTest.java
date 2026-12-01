package com.hero.shoppicker.presentation.common;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;

public final class FormattersTest {

    @Test
    public void currencyFormatter_formatsRupiahWithoutDecimals() {
        assertEquals("Rp27.000", CurrencyFormatter.formatRupiah(new BigDecimal("27000")));
        assertEquals("Rp17.500", CurrencyFormatter.formatRupiah(new BigDecimal("17500.0000")));
        assertEquals("Rp0", CurrencyFormatter.formatRupiah(BigDecimal.ZERO));
    }

    @Test
    public void dateTimeFormatter_formatsIndonesianRetailTimestamp() {
        assertEquals(
                "10 Agu 2026, 19:24",
                DateTimeFormatterUtil.formatDisplay("2026-08-10T19:24:00+07:00")
        );
        assertEquals("-", DateTimeFormatterUtil.formatDisplay(null));
    }
}
