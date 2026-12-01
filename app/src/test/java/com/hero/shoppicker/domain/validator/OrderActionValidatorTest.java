package com.hero.shoppicker.domain.validator;

import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.FulfillmentStatus;
import com.hero.shoppicker.domain.model.HhtPickingSession;
import com.hero.shoppicker.domain.model.HhtPickingStatus;
import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.domain.model.OrderItem;
import com.hero.shoppicker.domain.model.OrderStatus;
import com.hero.shoppicker.domain.model.PaymentStatus;
import com.hero.shoppicker.domain.model.Result;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class OrderActionValidatorTest {

    private static Order sampleOrder(OrderStatus orderStatus, HhtPickingStatus hhtStatus) {
        OrderItem item = OrderItem.builder()
                .id("itm-1")
                .orderId("ord-1")
                .productId("prd-1")
                .productVariantId("var-1")
                .skuSnapshot("2670539")
                .productNameSnapshot("TELUR CURAH 15 BUTIR")
                .variantNameSnapshot("Default")
                .quantity(new BigDecimal("3"))
                .unitPrice(new BigDecimal("27000"))
                .totalAmount(new BigDecimal("81000"))
                .fulfillmentStatus(FulfillmentStatus.UNFULFILLED)
                .createdAtIso("2026-08-10T19:24:00+07:00")
                .shippedQty(new BigDecimal("2"))
                .storePrice(new BigDecimal("25000"))
                .barcode("8991002670539")
                .build();

        return Order.builder()
                .id("ord-1")
                .organizationId("org-1")
                .storeId("store-0112")
                .orderNumber("2608101UFFD2D7")
                .orderStatus(orderStatus)
                .fulfillmentStatus(FulfillmentStatus.UNFULFILLED)
                .paymentStatus(PaymentStatus.UNPAID)
                .subtotalAmount(new BigDecimal("81000"))
                .totalAmount(new BigDecimal("81000"))
                .orderedAtIso("2026-08-10T19:24:00+07:00")
                .createdAtIso("2026-08-10T19:24:00+07:00")
                .items(Collections.singletonList(item))
                .pickingSession(new HhtPickingSession(
                        hhtStatus, "0112HHT01", "168", "IVAN", null, null, "GoSend", "Nita"
                ))
                .build();
    }

    @Test
    public void validateCanCreateOrder_requiresConfiguredDeviceAndPendingProcessedOrder() {
        Order pending = sampleOrder(OrderStatus.PROCESSED, HhtPickingStatus.PENDING);
        DeviceConfig validConfig = new DeviceConfig("0112HHT01", "168", "IVAN", "2026-08-10T19:00:00+07:00");

        assertFalse(OrderActionValidator.validateCanCreateOrder(pending, null).isSuccess());
        assertTrue(OrderActionValidator.validateCanCreateOrder(pending, validConfig).isSuccess());

        Order cancelled = sampleOrder(OrderStatus.CANCELLED, HhtPickingStatus.PENDING);
        assertFalse(OrderActionValidator.validateCanCreateOrder(cancelled, validConfig).isSuccess());
    }

    @Test
    public void validateShippedQtyInput_handlesBoundsAndNonNumericGracefully() {
        OrderItem item = sampleOrder(OrderStatus.PROCESSED, HhtPickingStatus.DRAFT).getItems().get(0);

        assertEquals(new BigDecimal("2"), OrderActionValidator.validateShippedQtyInput(item, "2").getData());
        assertEquals(BigDecimal.ZERO, OrderActionValidator.validateShippedQtyInput(item, "0").getData());
        assertFalse(OrderActionValidator.validateShippedQtyInput(item, "-1").isSuccess());
        assertFalse(OrderActionValidator.validateShippedQtyInput(item, "4").isSuccess());
        assertFalse(OrderActionValidator.validateShippedQtyInput(item, "abc").isSuccess());
        assertFalse(OrderActionValidator.validateShippedQtyInput(item, "").isSuccess());
    }

    @Test
    public void validateCanDelete_enforcesShopeeCancelGuard() {
        Order activePending = sampleOrder(OrderStatus.PROCESSED, HhtPickingStatus.PENDING);
        assertFalse(OrderActionValidator.validateCanDelete(activePending).isSuccess());

        Order cancelledPending = sampleOrder(OrderStatus.CANCELLED, HhtPickingStatus.PENDING);
        assertTrue(OrderActionValidator.validateCanDelete(cancelledPending).isSuccess());

        Order completedOrder = sampleOrder(OrderStatus.COMPLETED, HhtPickingStatus.COMPLETED);
        assertFalse(OrderActionValidator.validateCanDelete(completedOrder).isSuccess());
    }

    @Test
    public void validateCompleteHandover_verifiesInvoiceAndExactCardMatch() {
        Order suspend = sampleOrder(OrderStatus.PROCESSED, HhtPickingStatus.SUSPEND_PICKING);

        assertFalse(OrderActionValidator.validateCompleteHandover(suspend, "", "2608101UFFD2D7").isSuccess());
        assertFalse(OrderActionValidator.validateCompleteHandover(suspend, "6LDN", "WRONG_NO").isSuccess());

        Result<OrderActionValidator.CompleteHandoverInput> ok =
                OrderActionValidator.validateCompleteHandover(suspend, " 6ldn ", "2608101uffd2d7");
        assertTrue(ok.isSuccess());
        assertEquals("6LDN", ok.getData().getInvoiceNo());
        assertEquals("2608101UFFD2D7", ok.getData().getCardNo());
    }

    @Test
    public void findItemByScanCode_matchesSkuOrBarcode() {
        Order draft = sampleOrder(OrderStatus.PROCESSED, HhtPickingStatus.DRAFT);
        assertTrue(OrderActionValidator.findItemByScanCode(draft, "2670539").isSuccess());
        assertTrue(OrderActionValidator.findItemByScanCode(draft, "8991002670539").isSuccess());
        assertFalse(OrderActionValidator.findItemByScanCode(draft, "0000000").isSuccess());
    }

    @Test
    public void hasPartialPicking_detectsUnderPickedQuantities() {
        Order draft = sampleOrder(OrderStatus.PROCESSED, HhtPickingStatus.DRAFT);
        assertTrue(OrderActionValidator.hasPartialPicking(draft, Map.of("itm-1", new BigDecimal("2"))));
        assertFalse(OrderActionValidator.hasPartialPicking(draft, Map.of("itm-1", new BigDecimal("3"))));
    }
}
