package com.hero.shoppicker.domain.model;

/**
 * Order fulfillment status mirroring [sales].[Orders].[FulfillmentStatus] and [sales].[OrderItems].[FulfillmentStatus].
 */
public enum FulfillmentStatus {
    UNFULFILLED(0, "Unfulfilled"),
    PARTIAL(1, "Partial"),
    READY_FOR_PICKUP(2, "Ready for Pickup"),
    FULFILLED(3, "Fulfilled");

    private final int code;
    private final String label;

    FulfillmentStatus(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static FulfillmentStatus fromCode(int code) {
        for (FulfillmentStatus value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown FulfillmentStatus code: " + code);
    }
}
