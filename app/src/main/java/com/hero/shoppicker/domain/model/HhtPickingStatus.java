package com.hero.shoppicker.domain.model;

/**
 * HHT operational Shop Picker workflow status.
 */
public enum HhtPickingStatus {
    PENDING(1, "Pending"),
    DRAFT(2, "Draft"),
    SUSPEND_PICKING(3, "Suspend Picking"),
    COMPLETED(4, "Completed");

    private final int code;
    private final String label;

    HhtPickingStatus(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static HhtPickingStatus fromCode(int code) {
        for (HhtPickingStatus value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown HhtPickingStatus code: " + code);
    }
}
