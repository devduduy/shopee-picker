package com.hero.shoppicker.domain.model;

/**
 * Payment settlement status mirroring [sales].[Orders].[PaymentStatus] (tinyint).
 */
public enum PaymentStatus {
    UNPAID(0, "Unpaid"),
    PAID(1, "Paid"),
    REFUNDED(2, "Refunded");

    private final int code;
    private final String label;

    PaymentStatus(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static PaymentStatus fromCode(int code) {
        for (PaymentStatus value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown PaymentStatus code: " + code);
    }
}
