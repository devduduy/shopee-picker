package com.hero.shoppicker.data.seed;

import com.hero.shoppicker.domain.model.FulfillmentStatus;
import com.hero.shoppicker.domain.model.HhtPickingSession;
import com.hero.shoppicker.domain.model.HhtPickingStatus;
import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.domain.model.OrderItem;
import com.hero.shoppicker.domain.model.OrderRefund;
import com.hero.shoppicker.domain.model.OrderReturn;
import com.hero.shoppicker.domain.model.OrderStatus;
import com.hero.shoppicker.domain.model.PaymentStatus;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Provides realistic Hero Supermarket Shopee orders covering every state transition and edge case.
 */
public final class DummyOrderSeeder {
    public static final String ORG_ID = "00000000-0000-0000-0000-000000000001";
    public static final String STORE_ID_0112 = "11111111-1111-1111-1111-000000000112";

    private DummyOrderSeeder() {
    }

    public static List<Order> createInitialOrders() {
        List<Order> orders = new ArrayList<>();

        // 1. 2608101UFFD2D7 — PENDING, Shopee PROCESSED (matches thermal receipt guide)
        String order1Id = "ord-0001-2608101UFFD2D7";
        OrderItem o1Item1 = item(
                "itm-0001-1", order1Id, "2670539", "8991002670539",
                "TELUR CURAH 15 BUTIR", "Default",
                3, "27000", "25000", 0, FulfillmentStatus.UNFULFILLED,
                "2026-08-10T19:24:00+07:00", "FRESH"
        );
        orders.add(buildOrder(
                order1Id, "2608101UFFD2D7", OrderStatus.PROCESSED, FulfillmentStatus.UNFULFILLED, PaymentStatus.UNPAID,
                "2026-08-10T19:24:00+07:00", null, null, null,
                Collections.singletonList(o1Item1),
                HhtPickingSession.pending("GoSend Instant Prioritas", "Nita"),
                Collections.emptyList(), Collections.emptyList()
        ));

        // 2. 260716SXKXHDCJ — PENDING, Shopee PROCESSED — 3 items (multi-item picking & scan +1)
        String order2Id = "ord-0002-260716SXKXHDCJ";
        OrderItem o2Item1 = item(
                "itm-0002-1", order2Id, "3052850", "8992753052850",
                "ROSE BRAND GULA KRISTAL PUTIH 1KG", "1 Kg Pack",
                2, "17500", "17500", 0, FulfillmentStatus.UNFULFILLED,
                "2026-08-10T19:15:00+07:00", "GROCERY"
        );
        OrderItem o2Item2 = item(
                "itm-0002-2", order2Id, "2819402", "8998882819402",
                "TROPICAL MINYAK GORENG 2L", "Pouch 2L",
                1, "38000", "36500", 0, FulfillmentStatus.UNFULFILLED,
                "2026-08-10T19:15:00+07:00", "GROCERY"
        );
        OrderItem o2Item3 = item(
                "itm-0002-3", order2Id, "2049101", "8991002049101",
                "SUSU UHT FULL CREAM 1L", "Plain 1L",
                2, "19500", "18900", 0, FulfillmentStatus.UNFULFILLED,
                "2026-08-10T19:15:00+07:00", "DAIRY"
        );
        orders.add(buildOrder(
                order2Id, "260716SXKXHDCJ", OrderStatus.PROCESSED, FulfillmentStatus.UNFULFILLED, PaymentStatus.UNPAID,
                "2026-08-10T19:15:00+07:00", null, null, null,
                Arrays.asList(o2Item1, o2Item2, o2Item3),
                HhtPickingSession.pending("GrabExpress Instant", "bundahauzan"),
                Collections.emptyList(), Collections.emptyList()
        ));

        // 3. 2608109CANCEL1 — PENDING, Shopee CANCELLED (tests positive Delete guardrail)
        String order3Id = "ord-0003-2608109CANCEL1";
        OrderItem o3Item1 = item(
                "itm-0003-1", order3Id, "4102938", "8994102938001",
                "BLUEBERRY CN 125GR", "Punnet 125g",
                2, "35000", "34000", 0, FulfillmentStatus.UNFULFILLED,
                "2026-08-10T18:50:00+07:00", "FRESH"
        );
        orders.add(buildOrder(
                order3Id, "2608109CANCEL1", OrderStatus.CANCELLED, FulfillmentStatus.UNFULFILLED, PaymentStatus.UNPAID,
                "2026-08-10T18:50:00+07:00", null, "2026-08-10T18:58:00+07:00", null,
                Collections.singletonList(o3Item1),
                HhtPickingSession.pending("SPX Instant", "Rafi Pratama"),
                Collections.emptyList(), Collections.emptyList()
        ));

        // 4. 260716T0S40GEQ — DRAFT, Shopee PROCESSED (partial shipped qty for warning test)
        String order4Id = "ord-0004-260716T0S40GEQ";
        OrderItem o4Item1 = item(
                "itm-0004-1", order4Id, "3052850", "8992753052850",
                "ROSE BRAND GULA KRISTAL PUTIH 1KG", "Default",
                2, "17500", "17500", 1, FulfillmentStatus.PARTIAL,
                "2026-08-10T18:40:00+07:00", "GROCERY"
        );
        OrderItem o4Item2 = item(
                "itm-0004-2", order4Id, "2819402", "8998882819402",
                "TROPICAL MINYAK GORENG 2L", "Pouch 2L",
                1, "38000", "36500", 1, FulfillmentStatus.FULFILLED,
                "2026-08-10T18:40:00+07:00", "GROCERY"
        );
        orders.add(buildOrder(
                order4Id, "260716T0S40GEQ", OrderStatus.PROCESSED, FulfillmentStatus.PARTIAL, PaymentStatus.UNPAID,
                "2026-08-10T18:40:00+07:00", null, null, null,
                Arrays.asList(o4Item1, o4Item2),
                new HhtPickingSession(
                        HhtPickingStatus.DRAFT,
                        "0112HHT01", "168", "IVAN",
                        null, null, "SPX Instant Prioritas", "Dewi Lestari"
                ),
                Collections.emptyList(), Collections.emptyList()
        ));

        // 5. 2608118DRAFT02 — DRAFT, Shopee PROCESSED — 1 item (resume draft)
        String order5Id = "ord-0005-2608118DRAFT02";
        OrderItem o5Item1 = item(
                "itm-0005-1", order5Id, "1042309", "8992001042309",
                "SARI ROTI TAWAR KUPAS", "350gr",
                2, "18500", "18000", 2, FulfillmentStatus.FULFILLED,
                "2026-08-10T18:32:00+07:00", "BAKERY"
        );
        orders.add(buildOrder(
                order5Id, "2608118DRAFT02", OrderStatus.PROCESSED, FulfillmentStatus.PARTIAL, PaymentStatus.UNPAID,
                "2026-08-10T18:32:00+07:00", null, null, null,
                Collections.singletonList(o5Item1),
                new HhtPickingSession(
                        HhtPickingStatus.DRAFT,
                        "0112HHT01", "168", "IVAN",
                        null, null, "GoSend Instant Prioritas", "Kevin Wijaya"
                ),
                Collections.emptyList(), Collections.emptyList()
        ));

        // 6. 260716T0VQD09V — SUSPEND_PICKING, Shopee PROCESSED — 2 items (Complete & Revert test)
        String order6Id = "ord-0006-260716T0VQD09V";
        OrderItem o6Item1 = item(
                "itm-0006-1", order6Id, "3052850", "8992753052850",
                "ROSE BRAND GULA KRISTAL PUTIH 1KG", "Default",
                1, "17500", "17500", 1, FulfillmentStatus.FULFILLED,
                "2026-08-10T18:10:00+07:00", "GROCERY"
        );
        OrderItem o6Item2 = item(
                "itm-0006-2", order6Id, "2670539", "8991002670539",
                "TELUR CURAH 15 BUTIR", "Default",
                1, "27000", "25000", 1, FulfillmentStatus.FULFILLED,
                "2026-08-10T18:10:00+07:00", "FRESH"
        );
        orders.add(buildOrder(
                order6Id, "260716T0VQD09V", OrderStatus.PROCESSED, FulfillmentStatus.READY_FOR_PICKUP, PaymentStatus.UNPAID,
                "2026-08-10T18:10:00+07:00", null, null, null,
                Arrays.asList(o6Item1, o6Item2),
                new HhtPickingSession(
                        HhtPickingStatus.SUSPEND_PICKING,
                        "0112HHT01", "168", "IVAN",
                        null, null, "GoSend Instant Prioritas", "Arif Rahman"
                ),
                Collections.emptyList(), Collections.emptyList()
        ));

        // 7. 2608117SUSP002 — SUSPEND_PICKING, Shopee CANCELLED (Delete from Suspend Picking test)
        String order7Id = "ord-0007-2608117SUSP002";
        OrderItem o7Item1 = item(
                "itm-0007-1", order7Id, "5088120", "8990050881204",
                "INDOMIE GORENG SPECIAL 5 PACK", "5 x 85gr",
                2, "16500", "15900", 2, FulfillmentStatus.FULFILLED,
                "2026-08-10T17:55:00+07:00", "GROCERY"
        );
        orders.add(buildOrder(
                order7Id, "2608117SUSP002", OrderStatus.CANCELLED, FulfillmentStatus.READY_FOR_PICKUP, PaymentStatus.UNPAID,
                "2026-08-10T17:55:00+07:00", null, "2026-08-10T18:02:00+07:00", null,
                Collections.singletonList(o7Item1),
                new HhtPickingSession(
                        HhtPickingStatus.SUSPEND_PICKING,
                        "0112HHT01", "168", "IVAN",
                        null, null, "GrabExpress Instant", "Melisa Putri"
                ),
                Collections.emptyList(), Collections.emptyList()
        ));

        // 8. 2608095COMP001 — COMPLETED, Shopee COMPLETED (Invoice 6LDN, PAID)
        String order8Id = "ord-0008-2608095COMP001";
        OrderItem o8Item1 = item(
                "itm-0008-1", order8Id, "2670539", "8991002670539",
                "TELUR CURAH 15 BUTIR", "Default",
                2, "27000", "25000", 2, FulfillmentStatus.FULFILLED,
                "2026-08-10T16:20:00+07:00", "FRESH"
        );
        OrderItem o8Item2 = item(
                "itm-0008-2", order8Id, "2819402", "8998882819402",
                "TROPICAL MINYAK GORENG 2L", "Pouch 2L",
                1, "38000", "36500", 1, FulfillmentStatus.FULFILLED,
                "2026-08-10T16:20:00+07:00", "GROCERY"
        );
        orders.add(buildOrder(
                order8Id, "2608095COMP001", OrderStatus.COMPLETED, FulfillmentStatus.FULFILLED, PaymentStatus.PAID,
                "2026-08-10T16:20:00+07:00", "2026-08-10T16:42:00+07:00", null, "2026-08-10T16:42:00+07:00",
                Arrays.asList(o8Item1, o8Item2),
                new HhtPickingSession(
                        HhtPickingStatus.COMPLETED,
                        "0112HHT01", "168", "IVAN",
                        "6LDN", "2608095COMP001", "GoSend Instant Prioritas", "Surya Pratama"
                ),
                Collections.emptyList(), Collections.emptyList()
        ));

        // 9. 2608094COMP002 — COMPLETED, Shopee COMPLETED + Return & Refund audit record
        String order9Id = "ord-0009-2608094COMP002";
        OrderItem o9Item1 = item(
                "itm-0009-1", order9Id, "2049101", "8991002049101",
                "SUSU UHT FULL CREAM 1L", "Plain 1L",
                2, "19500", "18900", 2, FulfillmentStatus.FULFILLED,
                "2026-08-10T15:05:00+07:00", "DAIRY"
        );
        OrderItem o9Item2 = item(
                "itm-0009-2", order9Id, "4901120", "8994901120003",
                "APEL FUJI PREMIUM 500G", "Pack 500g",
                1, "29000", "28500", 1, FulfillmentStatus.FULFILLED,
                "2026-08-10T15:05:00+07:00", "FRESH"
        );
        OrderReturn ret9 = new OrderReturn(
                "ret-0009-1", order9Id, "RTN-2608094-01", "SHP-RTN-9941",
                1, 3, "DAMAGED_ITEM", "1 karton Susu UHT penyok saat tiba",
                "2026-08-10T17:10:00+07:00", "2026-08-10T17:35:00+07:00", "SPX-RTN-00192"
        );
        OrderRefund ref9 = new OrderRefund(
                "ref-0009-1", order9Id, "ret-0009-1", "RFD-2608094-01", "SHP-RFD-7740",
                2, "SHOPEEPAY", new BigDecimal("19500.0000"), "IDR",
                2, "PARTIAL_REFUND", "Refund 1 item Susu UHT rusak",
                "2026-08-10T17:36:00+07:00", "2026-08-10T17:40:00+07:00"
        );
        orders.add(buildOrder(
                order9Id, "2608094COMP002", OrderStatus.COMPLETED, FulfillmentStatus.FULFILLED, PaymentStatus.PAID,
                "2026-08-10T15:05:00+07:00", "2026-08-10T15:28:00+07:00", null, "2026-08-10T15:28:00+07:00",
                Arrays.asList(o9Item1, o9Item2),
                new HhtPickingSession(
                        HhtPickingStatus.COMPLETED,
                        "0112HHT02", "102", "SITI RAHMA",
                        "9KMP", "2608094COMP002", "GrabExpress Instant", "Hendra Gunawan"
                ),
                Collections.singletonList(ret9),
                Collections.singletonList(ref9)
        ));

        return orders;
    }

    private static OrderItem item(
            String id,
            String orderId,
            String sku,
            String barcode,
            String name,
            String variant,
            int orderedQty,
            String unitPrice,
            String storePrice,
            int shippedQty,
            FulfillmentStatus itemStatus,
            String createdAtIso,
            String categoryTag
    ) {
        BigDecimal qty = new BigDecimal(orderedQty);
        BigDecimal price = new BigDecimal(unitPrice);
        BigDecimal lineTotal = price.multiply(qty);
        return OrderItem.builder()
                .id(id)
                .orderId(orderId)
                .productId("prd-" + sku)
                .productVariantId("var-" + sku)
                .skuSnapshot(sku)
                .productNameSnapshot(name)
                .variantNameSnapshot(variant)
                .quantity(qty)
                .unitPrice(price)
                .discountAmount(BigDecimal.ZERO)
                .taxAmount(BigDecimal.ZERO)
                .totalAmount(lineTotal)
                .fulfillmentStatus(itemStatus)
                .createdAtIso(createdAtIso)
                .shippedQty(new BigDecimal(shippedQty))
                .storePrice(new BigDecimal(storePrice))
                .barcode(barcode)
                .categoryTag(categoryTag)
                .build();
    }

    private static Order buildOrder(
            String id,
            String orderNumber,
            OrderStatus orderStatus,
            FulfillmentStatus fulfillmentStatus,
            PaymentStatus paymentStatus,
            String orderedAtIso,
            String paidAtIso,
            String cancelledAtIso,
            String completedAtIso,
            List<OrderItem> items,
            HhtPickingSession pickingSession,
            List<OrderReturn> returns,
            List<OrderRefund> refunds
    ) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItem item : items) {
            subtotal = subtotal.add(item.getTotalAmount());
        }
        return Order.builder()
                .id(id)
                .organizationId(ORG_ID)
                .storeId(STORE_ID_0112)
                .orderNumber(orderNumber)
                .orderSource("SHOPEE")
                .orderStatus(orderStatus)
                .fulfillmentStatus(fulfillmentStatus)
                .paymentStatus(paymentStatus)
                .currencyCode("IDR")
                .subtotalAmount(subtotal)
                .discountAmount(BigDecimal.ZERO)
                .shippingAmount(BigDecimal.ZERO)
                .taxAmount(BigDecimal.ZERO)
                .totalAmount(subtotal)
                .orderedAtIso(orderedAtIso)
                .paidAtIso(paidAtIso)
                .cancelledAtIso(cancelledAtIso)
                .completedAtIso(completedAtIso)
                .createdAtIso(orderedAtIso)
                .createdBy("SHOPEE_SYNC")
                .items(items)
                .pickingSession(pickingSession)
                .returns(returns)
                .refunds(refunds)
                .build();
    }
}
