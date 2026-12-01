package com.hero.shoppicker.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable line item mirroring [sales].[OrderItems] plus HHT physical picking attributes.
 */
public final class OrderItem {
    private final String id;
    private final String orderId;
    private final String productId;
    private final String productVariantId;
    private final String skuSnapshot;
    private final String productNameSnapshot;
    private final String variantNameSnapshot;
    private final BigDecimal quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal discountAmount;
    private final BigDecimal taxAmount;
    private final BigDecimal totalAmount;
    private final FulfillmentStatus fulfillmentStatus;
    private final String createdAtIso;
    private final String updatedAtIso;
    private final String rowVersion;
    private final BigDecimal shippedQty;
    private final BigDecimal storePrice;
    private final String barcode;
    private final String categoryTag;

    private OrderItem(Builder builder) {
        this.id = Objects.requireNonNull(builder.id, "id must not be null");
        this.orderId = Objects.requireNonNull(builder.orderId, "orderId must not be null");
        this.productId = Objects.requireNonNull(builder.productId, "productId must not be null");
        this.productVariantId = Objects.requireNonNull(builder.productVariantId, "productVariantId must not be null");
        this.skuSnapshot = Objects.requireNonNull(builder.skuSnapshot, "skuSnapshot must not be null");
        this.productNameSnapshot = Objects.requireNonNull(builder.productNameSnapshot, "productNameSnapshot must not be null");
        this.variantNameSnapshot = builder.variantNameSnapshot;
        this.quantity = Objects.requireNonNull(builder.quantity, "quantity must not be null");
        this.unitPrice = Objects.requireNonNull(builder.unitPrice, "unitPrice must not be null");
        this.discountAmount = builder.discountAmount != null ? builder.discountAmount : BigDecimal.ZERO;
        this.taxAmount = builder.taxAmount != null ? builder.taxAmount : BigDecimal.ZERO;
        this.totalAmount = Objects.requireNonNull(builder.totalAmount, "totalAmount must not be null");
        this.fulfillmentStatus = Objects.requireNonNull(builder.fulfillmentStatus, "fulfillmentStatus must not be null");
        this.createdAtIso = Objects.requireNonNull(builder.createdAtIso, "createdAtIso must not be null");
        this.updatedAtIso = builder.updatedAtIso;
        this.rowVersion = builder.rowVersion;
        this.shippedQty = builder.shippedQty != null ? builder.shippedQty : BigDecimal.ZERO;
        this.storePrice = builder.storePrice != null ? builder.storePrice : builder.unitPrice;
        this.barcode = builder.barcode != null ? builder.barcode : builder.skuSnapshot;
        this.categoryTag = builder.categoryTag != null ? builder.categoryTag : "GROCERY";
    }

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder()
                .id(id)
                .orderId(orderId)
                .productId(productId)
                .productVariantId(productVariantId)
                .skuSnapshot(skuSnapshot)
                .productNameSnapshot(productNameSnapshot)
                .variantNameSnapshot(variantNameSnapshot)
                .quantity(quantity)
                .unitPrice(unitPrice)
                .discountAmount(discountAmount)
                .taxAmount(taxAmount)
                .totalAmount(totalAmount)
                .fulfillmentStatus(fulfillmentStatus)
                .createdAtIso(createdAtIso)
                .updatedAtIso(updatedAtIso)
                .rowVersion(rowVersion)
                .shippedQty(shippedQty)
                .storePrice(storePrice)
                .barcode(barcode)
                .categoryTag(categoryTag);
    }

    public OrderItem withShippedQty(BigDecimal newShippedQty, FulfillmentStatus newStatus, String updatedAtIso) {
        return toBuilder()
                .shippedQty(newShippedQty)
                .fulfillmentStatus(newStatus)
                .updatedAtIso(updatedAtIso)
                .build();
    }

    public String getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductVariantId() {
        return productVariantId;
    }

    public String getSkuSnapshot() {
        return skuSnapshot;
    }

    public String getProductNameSnapshot() {
        return productNameSnapshot;
    }

    public String getVariantNameSnapshot() {
        return variantNameSnapshot;
    }

    public String getDisplayVariantName() {
        return (variantNameSnapshot == null || variantNameSnapshot.trim().isEmpty())
                ? "Default"
                : variantNameSnapshot.trim();
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public FulfillmentStatus getFulfillmentStatus() {
        return fulfillmentStatus;
    }

    public String getCreatedAtIso() {
        return createdAtIso;
    }

    public String getUpdatedAtIso() {
        return updatedAtIso;
    }

    public String getRowVersion() {
        return rowVersion;
    }

    public BigDecimal getShippedQty() {
        return shippedQty;
    }

    public BigDecimal getStorePrice() {
        return storePrice;
    }

    public String getBarcode() {
        return barcode;
    }

    public String getCategoryTag() {
        return categoryTag;
    }

    public boolean isFullyPicked() {
        return shippedQty.compareTo(quantity) == 0;
    }

    public boolean isPartiallyPicked() {
        return shippedQty.compareTo(BigDecimal.ZERO) > 0 && shippedQty.compareTo(quantity) < 0;
    }

    public static final class Builder {
        private String id;
        private String orderId;
        private String productId;
        private String productVariantId;
        private String skuSnapshot;
        private String productNameSnapshot;
        private String variantNameSnapshot;
        private BigDecimal quantity;
        private BigDecimal unitPrice;
        private BigDecimal discountAmount;
        private BigDecimal taxAmount;
        private BigDecimal totalAmount;
        private FulfillmentStatus fulfillmentStatus = FulfillmentStatus.UNFULFILLED;
        private String createdAtIso;
        private String updatedAtIso;
        private String rowVersion = "0x0000000000000001";
        private BigDecimal shippedQty = BigDecimal.ZERO;
        private BigDecimal storePrice;
        private String barcode;
        private String categoryTag = "GROCERY";

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder orderId(String orderId) {
            this.orderId = orderId;
            return this;
        }

        public Builder productId(String productId) {
            this.productId = productId;
            return this;
        }

        public Builder productVariantId(String productVariantId) {
            this.productVariantId = productVariantId;
            return this;
        }

        public Builder skuSnapshot(String skuSnapshot) {
            this.skuSnapshot = skuSnapshot;
            return this;
        }

        public Builder productNameSnapshot(String productNameSnapshot) {
            this.productNameSnapshot = productNameSnapshot;
            return this;
        }

        public Builder variantNameSnapshot(String variantNameSnapshot) {
            this.variantNameSnapshot = variantNameSnapshot;
            return this;
        }

        public Builder quantity(BigDecimal quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder unitPrice(BigDecimal unitPrice) {
            this.unitPrice = unitPrice;
            return this;
        }

        public Builder discountAmount(BigDecimal discountAmount) {
            this.discountAmount = discountAmount;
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

        public Builder fulfillmentStatus(FulfillmentStatus fulfillmentStatus) {
            this.fulfillmentStatus = fulfillmentStatus;
            return this;
        }

        public Builder createdAtIso(String createdAtIso) {
            this.createdAtIso = createdAtIso;
            return this;
        }

        public Builder updatedAtIso(String updatedAtIso) {
            this.updatedAtIso = updatedAtIso;
            return this;
        }

        public Builder rowVersion(String rowVersion) {
            this.rowVersion = rowVersion;
            return this;
        }

        public Builder shippedQty(BigDecimal shippedQty) {
            this.shippedQty = shippedQty;
            return this;
        }

        public Builder storePrice(BigDecimal storePrice) {
            this.storePrice = storePrice;
            return this;
        }

        public Builder barcode(String barcode) {
            this.barcode = barcode;
            return this;
        }

        public Builder categoryTag(String categoryTag) {
            this.categoryTag = categoryTag;
            return this;
        }

        public OrderItem build() {
            return new OrderItem(this);
        }
    }
}
