package com.hero.shoppicker.domain.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable marketplace order aggregate mirroring [sales].[Orders] and HHT operational state.
 */
public final class Order {
    private final String id;
    private final String organizationId;
    private final String storeId;
    private final String orderNumber;
    private final String orderSource;
    private final OrderStatus orderStatus;
    private final FulfillmentStatus fulfillmentStatus;
    private final PaymentStatus paymentStatus;
    private final String currencyCode;
    private final BigDecimal subtotalAmount;
    private final BigDecimal discountAmount;
    private final BigDecimal shippingAmount;
    private final BigDecimal taxAmount;
    private final BigDecimal totalAmount;
    private final String customerId;
    private final String orderedAtIso;
    private final String paidAtIso;
    private final String cancelledAtIso;
    private final String completedAtIso;
    private final String createdAtIso;
    private final String createdBy;
    private final String updatedAtIso;
    private final String updatedBy;
    private final String rowVersion;
    private final List<OrderItem> items;
    private final HhtPickingSession pickingSession;
    private final List<OrderReturn> returns;
    private final List<OrderRefund> refunds;

    private Order(Builder builder) {
        this.id = Objects.requireNonNull(builder.id, "id must not be null");
        this.organizationId = Objects.requireNonNull(builder.organizationId, "organizationId must not be null");
        this.storeId = Objects.requireNonNull(builder.storeId, "storeId must not be null");
        this.orderNumber = Objects.requireNonNull(builder.orderNumber, "orderNumber must not be null");
        this.orderSource = Objects.requireNonNull(builder.orderSource, "orderSource must not be null");
        this.orderStatus = Objects.requireNonNull(builder.orderStatus, "orderStatus must not be null");
        this.fulfillmentStatus = Objects.requireNonNull(builder.fulfillmentStatus, "fulfillmentStatus must not be null");
        this.paymentStatus = Objects.requireNonNull(builder.paymentStatus, "paymentStatus must not be null");
        this.currencyCode = Objects.requireNonNull(builder.currencyCode, "currencyCode must not be null");
        this.subtotalAmount = Objects.requireNonNull(builder.subtotalAmount, "subtotalAmount must not be null");
        this.discountAmount = builder.discountAmount != null ? builder.discountAmount : BigDecimal.ZERO;
        this.shippingAmount = builder.shippingAmount != null ? builder.shippingAmount : BigDecimal.ZERO;
        this.taxAmount = builder.taxAmount != null ? builder.taxAmount : BigDecimal.ZERO;
        this.totalAmount = Objects.requireNonNull(builder.totalAmount, "totalAmount must not be null");
        this.customerId = builder.customerId;
        this.orderedAtIso = Objects.requireNonNull(builder.orderedAtIso, "orderedAtIso must not be null");
        this.paidAtIso = builder.paidAtIso;
        this.cancelledAtIso = builder.cancelledAtIso;
        this.completedAtIso = builder.completedAtIso;
        this.createdAtIso = Objects.requireNonNull(builder.createdAtIso, "createdAtIso must not be null");
        this.createdBy = Objects.requireNonNull(builder.createdBy, "createdBy must not be null");
        this.updatedAtIso = builder.updatedAtIso;
        this.updatedBy = builder.updatedBy;
        this.rowVersion = builder.rowVersion;
        this.items = Collections.unmodifiableList(new ArrayList<>(builder.items));
        this.pickingSession = Objects.requireNonNull(builder.pickingSession, "pickingSession must not be null");
        this.returns = Collections.unmodifiableList(new ArrayList<>(builder.returns));
        this.refunds = Collections.unmodifiableList(new ArrayList<>(builder.refunds));
    }

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder()
                .id(id)
                .organizationId(organizationId)
                .storeId(storeId)
                .orderNumber(orderNumber)
                .orderSource(orderSource)
                .orderStatus(orderStatus)
                .fulfillmentStatus(fulfillmentStatus)
                .paymentStatus(paymentStatus)
                .currencyCode(currencyCode)
                .subtotalAmount(subtotalAmount)
                .discountAmount(discountAmount)
                .shippingAmount(shippingAmount)
                .taxAmount(taxAmount)
                .totalAmount(totalAmount)
                .customerId(customerId)
                .orderedAtIso(orderedAtIso)
                .paidAtIso(paidAtIso)
                .cancelledAtIso(cancelledAtIso)
                .completedAtIso(completedAtIso)
                .createdAtIso(createdAtIso)
                .createdBy(createdBy)
                .updatedAtIso(updatedAtIso)
                .updatedBy(updatedBy)
                .rowVersion(rowVersion)
                .items(items)
                .pickingSession(pickingSession)
                .returns(returns)
                .refunds(refunds);
    }

    public String getId() {
        return id;
    }

    public String getOrganizationId() {
        return organizationId;
    }

    public String getStoreId() {
        return storeId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getOrderSource() {
        return orderSource;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public FulfillmentStatus getFulfillmentStatus() {
        return fulfillmentStatus;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public BigDecimal getSubtotalAmount() {
        return subtotalAmount;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public BigDecimal getShippingAmount() {
        return shippingAmount;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getOrderedAtIso() {
        return orderedAtIso;
    }

    public String getPaidAtIso() {
        return paidAtIso;
    }

    public String getCancelledAtIso() {
        return cancelledAtIso;
    }

    public String getCompletedAtIso() {
        return completedAtIso;
    }

    public String getCreatedAtIso() {
        return createdAtIso;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public String getUpdatedAtIso() {
        return updatedAtIso;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public String getRowVersion() {
        return rowVersion;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public HhtPickingSession getPickingSession() {
        return pickingSession;
    }

    public List<OrderReturn> getReturns() {
        return returns;
    }

    public List<OrderRefund> getRefunds() {
        return refunds;
    }

    public int getTotalItemLines() {
        return items.size();
    }

    public BigDecimal getTotalOrderedQty() {
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderItem item : items) {
            sum = sum.add(item.getQuantity());
        }
        return sum;
    }

    public BigDecimal getTotalShippedQty() {
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderItem item : items) {
            sum = sum.add(item.getShippedQty());
        }
        return sum;
    }

    public boolean isShopeeCancelled() {
        return orderStatus == OrderStatus.CANCELLED;
    }

    public boolean hasReturnsOrRefunds() {
        return !returns.isEmpty() || !refunds.isEmpty();
    }

    public static final class Builder {
        private String id;
        private String organizationId;
        private String storeId;
        private String orderNumber;
        private String orderSource = "SHOPEE";
        private OrderStatus orderStatus = OrderStatus.PROCESSED;
        private FulfillmentStatus fulfillmentStatus = FulfillmentStatus.UNFULFILLED;
        private PaymentStatus paymentStatus = PaymentStatus.UNPAID;
        private String currencyCode = "IDR";
        private BigDecimal subtotalAmount = BigDecimal.ZERO;
        private BigDecimal discountAmount = BigDecimal.ZERO;
        private BigDecimal shippingAmount = BigDecimal.ZERO;
        private BigDecimal taxAmount = BigDecimal.ZERO;
        private BigDecimal totalAmount = BigDecimal.ZERO;
        private String customerId;
        private String orderedAtIso;
        private String paidAtIso;
        private String cancelledAtIso;
        private String completedAtIso;
        private String createdAtIso;
        private String createdBy = "SHOPEE_SYNC";
        private String updatedAtIso;
        private String updatedBy;
        private String rowVersion = "0x0000000000000001";
        private List<OrderItem> items = Collections.emptyList();
        private HhtPickingSession pickingSession;
        private List<OrderReturn> returns = Collections.emptyList();
        private List<OrderRefund> refunds = Collections.emptyList();

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder organizationId(String organizationId) {
            this.organizationId = organizationId;
            return this;
        }

        public Builder storeId(String storeId) {
            this.storeId = storeId;
            return this;
        }

        public Builder orderNumber(String orderNumber) {
            this.orderNumber = orderNumber;
            return this;
        }

        public Builder orderSource(String orderSource) {
            this.orderSource = orderSource;
            return this;
        }

        public Builder orderStatus(OrderStatus orderStatus) {
            this.orderStatus = orderStatus;
            return this;
        }

        public Builder fulfillmentStatus(FulfillmentStatus fulfillmentStatus) {
            this.fulfillmentStatus = fulfillmentStatus;
            return this;
        }

        public Builder paymentStatus(PaymentStatus paymentStatus) {
            this.paymentStatus = paymentStatus;
            return this;
        }

        public Builder currencyCode(String currencyCode) {
            this.currencyCode = currencyCode;
            return this;
        }

        public Builder subtotalAmount(BigDecimal subtotalAmount) {
            this.subtotalAmount = subtotalAmount;
            return this;
        }

        public Builder discountAmount(BigDecimal discountAmount) {
            this.discountAmount = discountAmount;
            return this;
        }

        public Builder shippingAmount(BigDecimal shippingAmount) {
            this.shippingAmount = shippingAmount;
            return this;
        }

        public Builder taxAmount(BigDecimal taxAmount) {
            this.taxAmount = taxAmount;
            return this;
        }

        public Builder totalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
            return this;
        }

        public Builder customerId(String customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder orderedAtIso(String orderedAtIso) {
            this.orderedAtIso = orderedAtIso;
            return this;
        }

        public Builder paidAtIso(String paidAtIso) {
            this.paidAtIso = paidAtIso;
            return this;
        }

        public Builder cancelledAtIso(String cancelledAtIso) {
            this.cancelledAtIso = cancelledAtIso;
            return this;
        }

        public Builder completedAtIso(String completedAtIso) {
            this.completedAtIso = completedAtIso;
            return this;
        }

        public Builder createdAtIso(String createdAtIso) {
            this.createdAtIso = createdAtIso;
            return this;
        }

        public Builder createdBy(String createdBy) {
            this.createdBy = createdBy;
            return this;
        }

        public Builder updatedAtIso(String updatedAtIso) {
            this.updatedAtIso = updatedAtIso;
            return this;
        }

        public Builder updatedBy(String updatedBy) {
            this.updatedBy = updatedBy;
            return this;
        }

        public Builder rowVersion(String rowVersion) {
            this.rowVersion = rowVersion;
            return this;
        }

        public Builder items(List<OrderItem> items) {
            this.items = items != null ? items : Collections.emptyList();
            return this;
        }

        public Builder pickingSession(HhtPickingSession pickingSession) {
            this.pickingSession = pickingSession;
            return this;
        }

        public Builder returns(List<OrderReturn> returns) {
            this.returns = returns != null ? returns : Collections.emptyList();
            return this;
        }

        public Builder refunds(List<OrderRefund> refunds) {
            this.refunds = refunds != null ? refunds : Collections.emptyList();
            return this;
        }

        public Order build() {
            return new Order(this);
        }
    }
}
