package com.cjlu.hrms.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** One place for the text formats the tables and cards show. */
public final class Formats {

    private static final NumberFormat MONEY =
            NumberFormat.getNumberInstance(Locale.US);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    static {
        MONEY.setMinimumFractionDigits(2);
        MONEY.setMaximumFractionDigits(2);
    }

    private Formats() {
    }

    public static String money(double value) {
        return MONEY.format(BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP));
    }

    public static String date(java.time.LocalDate value) {
        return value == null ? "" : DATE.format(value);
    }

    public static String dateTime(java.time.LocalDateTime value) {
        return value == null ? "" : DATE_TIME.format(value);
    }

    public static String isoDate(java.time.LocalDate value) {
        return value == null ? "" : ISO_DATE.format(value);
    }
}