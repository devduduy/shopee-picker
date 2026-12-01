package com.hero.shoppicker.domain.model;

/**
 * Marketplace order lifecycle status mirroring [sales].[Orders].[OrderStatus] (tinyint).
 */
public enum OrderStatus {
    PROCESSED(1, "Processed"),
    CANCELLED(2, "Cancelled"),
    COMPLETED(3, "Completed");

    private final int code;
    private final String label;

    OrderStatus(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static OrderStatus fromCode(int code) {
        for (OrderStatus value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown OrderStatus code: " + code);
    }
}
