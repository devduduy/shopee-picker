package com.hero.shoppicker.domain.model;

import java.util.Objects;

/**
 * Immutable marketplace return audit record mirroring [sales].[OrderReturns].
 */
public final class OrderReturn {
    private final String id;
    private final String orderId;
    private final String returnNumber;
    private final String externalReturnId;
    private final int returnType;
    private final int status;
    private final String reasonCode;
    private final String reasonDescription;
    private final String requestedAtIso;
    private final String completedAtIso;
    private final String returnTrackingNumber;

    public OrderReturn(
            String id,
            String orderId,
            String returnNumber,
            String externalReturnId,
            int returnType,
            int status,
            String reasonCode,
            String reasonDescription,
            String requestedAtIso,
            String completedAtIso,
            String returnTrackingNumber
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.orderId = Objects.requireNonNull(orderId, "orderId must not be null");
        this.returnNumber = Objects.requireNonNull(returnNumber, "returnNumber must not be null");
        this.externalReturnId = externalReturnId;
        this.returnType = returnType;
        this.status = status;
        this.reasonCode = reasonCode;
        this.reasonDescription = reasonDescription;
        this.requestedAtIso = requestedAtIso;
        this.completedAtIso = completedAtIso;
        this.returnTrackingNumber = returnTrackingNumber;
    }

    public String getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getReturnNumber() {
        return returnNumber;
    }

    public String getExternalReturnId() {
        return externalReturnId;
    }

    public int getReturnType() {
        return returnType;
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

    public String getReturnTrackingNumber() {
        return returnTrackingNumber;
    }
}
