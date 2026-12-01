package com.hero.shoppicker.presentation.common;

import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

/**
 * Formats ISO-8601 timestamps into readable Indonesian retail date/time strings.
 */
public final class DateTimeFormatterUtil {
    private static final String[] MONTHS_ID = {
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    };

    private DateTimeFormatterUtil() {
    }

    public static String formatDisplay(String isoTimestamp) {
        if (isoTimestamp == null || isoTimestamp.trim().isEmpty()) {
            return "-";
        }
        try {
            OffsetDateTime dt = OffsetDateTime.parse(isoTimestamp.trim());
            String month = MONTHS_ID[dt.getMonthValue() - 1];
            return String.format(
                    java.util.Locale.ROOT,
                    "%02d %s %04d, %02d:%02d",
                    dt.getDayOfMonth(),
                    month,
                    dt.getYear(),
                    dt.getHour(),
                    dt.getMinute()
            );
        } catch (DateTimeParseException ex) {
            return isoTimestamp;
        }
    }
}
