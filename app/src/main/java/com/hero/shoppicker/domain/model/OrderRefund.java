package com.hero.shoppicker.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable refund audit record mirroring [sales].[OrderRefunds].
 */
public final class OrderRefund {
    private final String id;
    private final String orderId;
    private final String orderReturnId;
    private final String refundNumber;
    private final String externalRefundId;
    private final int refundType;
    private final String refundMethod;
    private final BigDecimal amount;
    private final String currencyCode;
    private final int status;
    private final String reasonCode;
    private final String reasonDescription;
    private final String requestedAtIso;
    private final String completedAtIso;

    public OrderRefund(
            String id,
            String orderId,
            String orderReturnId,
            String refundNumber,
            String externalRefundId,
            int refundType,
            String refundMethod,
            BigDecimal amount,
            String currencyCode,
            int status,
            String reasonCode,
            String reasonDescription,
            String requestedAtIso,
            String completedAtIso
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.orderId = Objects.requireNonNull(orderId, "orderId must not be null");
        this.orderReturnId = orderReturnId;
        this.refundNumber = Objects.requireNonNull(refundNumber, "refundNumber must not be null");
        this.externalRefundId = externalRefundId;
        this.refundType = refundType;
        this.refundMethod = refundMethod;
        this.amount = Objects.requireNonNull(amount, "amount must not be null");
        this.currencyCode = Objects.requireNonNull(currencyCode, "currencyCode must not be null");
        this.status = status;
        this.reasonCode = reasonCode;
        this.reasonDescription = reasonDescription;
        this.requestedAtIso = requestedAtIso;
        this.completedAtIso = completedAtIso;
    }

    public String getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getOrderReturnId() {
        return orderReturnId;
    }

    public String getRefundNumber() {
        return refundNumber;
    }

    public String getExternalRefundId() {
        return externalRefundId;
    }

    public int getRefundType() {
        return refundType;
    }

    public String getRefundMethod() {
        return refundMethod;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public int getStatus() {
        return status;
    }

    public String getReasonCode() {
        return reasonCode;
    }

    public String getReasonDescription() {
        return reasonDescription;
    }

    public String getRequestedAtIso() {
        return requestedAtIso;
    }

    public String getCompletedAtIso() {
        return completedAtIso;
    }
}
