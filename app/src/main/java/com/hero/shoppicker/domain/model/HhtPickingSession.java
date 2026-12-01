package com.hero.shoppicker.domain.model;

import java.util.Objects;

/**
 * Immutable operational HHT metadata attached to a marketplace order during picking and handover.
 */
public final class HhtPickingSession {
    private final HhtPickingStatus hhtStatus;
    private final String machineNumber;
    private final String cashierId;
    private final String cashierName;
    private final String invoiceNo;
    private final String cardNo;
    private final String courierService;
    private final String buyerName;

    public HhtPickingSession(
            HhtPickingStatus hhtStatus,
            String machineNumber,
            String cashierId,
            String cashierName,
            String invoiceNo,
            String cardNo,
            String courierService,
            String buyerName
    ) {
        this.hhtStatus = Objects.requireNonNull(hhtStatus, "hhtStatus must not be null");
        this.machineNumber = machineNumber;
        this.cashierId = cashierId;
        this.cashierName = cashierName;
        this.invoiceNo = invoiceNo;
        this.cardNo = cardNo;
        this.courierService = courierService;
        this.buyerName = buyerName;
    }

    public static HhtPickingSession pending(String courierService, String buyerName) {
        return new HhtPickingSession(
                HhtPickingStatus.PENDING,
                null,
                null,
                null,
                null,
                null,
                courierService,
                buyerName
        );
    }

    public HhtPickingSession withClaimed(String machineNumber, String cashierId, String cashierName) {
        return new HhtPickingSession(
                HhtPickingStatus.DRAFT,
                machineNumber,
                cashierId,
                cashierName,
                this.invoiceNo,
                this.cardNo,
                this.courierService,
                this.buyerName
        );
    }

    public HhtPickingSession withStatus(HhtPickingStatus newStatus) {
        return new HhtPickingSession(
                newStatus,
                this.machineNumber,
                this.cashierId,
                this.cashierName,
                this.invoiceNo,
                this.cardNo,
                this.courierService,
                this.buyerName
        );
    }

    public HhtPickingSession withCompleted(String invoiceNo, String cardNo) {
        return new HhtPickingSession(
                HhtPickingStatus.COMPLETED,
                this.machineNumber,
                this.cashierId,
                this.cashierName,
                invoiceNo,
                cardNo,
                this.courierService,
                this.buyerName
        );
    }

    public HhtPickingStatus getHhtStatus() {
        return hhtStatus;
    }

    public String getMachineNumber() {
        return machineNumber;
    }

    public String getCashierId() {
        return cashierId;
    }

    public String getCashierName() {
        return cashierName;
    }

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public String getCardNo() {
        return cardNo;
    }

    public String getCourierService() {
        return courierService;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public boolean hasAssignedTerminal() {
        return machineNumber != null && !machineNumber.trim().isEmpty()
                && cashierId != null && !cashierId.trim().isEmpty();
    }

    public String getCashierDisplay() {
        if (cashierId == null || cashierId.trim().isEmpty()) {
            return "-";
        }
        if (cashierName == null || cashierName.trim().isEmpty()) {
            return cashierId;
        }
        return cashierId + " - " + cashierName;
    }
}
