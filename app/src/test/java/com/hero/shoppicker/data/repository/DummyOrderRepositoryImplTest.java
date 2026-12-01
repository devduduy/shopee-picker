package com.hero.shoppicker.data.repository;

import com.hero.shoppicker.domain.model.DashboardSummary;
import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.FulfillmentStatus;
import com.hero.shoppicker.domain.model.HhtPickingStatus;
import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.domain.model.OrderStatus;
import com.hero.shoppicker.domain.model.PaymentStatus;
import com.hero.shoppicker.domain.model.Result;

import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public final class DummyOrderRepositoryImplTest {
    private DummyOrderRepositoryImpl repository;
    private DeviceConfig validDeviceConfig;

    @Before
    public void setUp() {
        repository = new DummyOrderRepositoryImpl();
        validDeviceConfig = new DeviceConfig("0112HHT01", "168", "IVAN", "2026-08-10T18:00:00+07:00");
    }

    @Test
    public void initialSeed_containsNineOrdersAndExpectedKpiSummary() {
        Result<List<Order>> orders = repository.getOrders();
        assertTrue(orders.isSuccess());
        assertEquals(9, orders.getData().size());

        DashboardSummary summary = repository.getDashboardSummary().getData();
        assertEquals(3, summary.getPendingCount());
        assertEquals(2, summary.getDraftCount());
        assertEquals(2, summary.getSuspendPickingCount());
        assertEquals(2, summary.getCompletedCount());
        assertEquals(7, summary.getTotalOngoingCount());
    }

    @Test
    public void fullOrderLifecycle_transitionsCleanlyFromPendingToCompletedPaid() {
        Order pending = repository.findOrderByNumber("2608101UFFD2D7").getData();
        assertEquals(HhtPickingStatus.PENDING, pending.getPickingSession().getHhtStatus());

        // Missing DeviceConfig blocked
        assertFalse(repository.createOrder(pending.getId(), null).isSuccess());

        // Create Order -> DRAFT with shippedQty defaulted to orderedQty (3)
        Result<Order> draftResult = repository.createOrder(pending.getId(), validDeviceConfig);
        assertTrue(draftResult.isSuccess());
        Order draft = draftResult.getData();
        assertEquals(HhtPickingStatus.DRAFT, draft.getPickingSession().getHhtStatus());
        assertEquals("0112HHT01", draft.getPickingSession().getMachineNumber());
        assertEquals(new BigDecimal("3"), draft.getItems().get(0).getShippedQty());

        // Save as Draft with partial qty (2)
        String itemId = draft.getItems().get(0).getId();
        Result<Order> savedDraft = repository.saveAsDraft(draft.getId(), Map.of(itemId, new BigDecimal("2")));
        assertTrue(savedDraft.isSuccess());
        assertEquals(HhtPickingStatus.DRAFT, savedDraft.getData().getPickingSession().getHhtStatus());
        assertEquals(new BigDecimal("2"), savedDraft.getData().getItems().get(0).getShippedQty());

        // Cannot Save (Ready) with 0 total shipped qty
        assertFalse(repository.saveSuspendPicking(draft.getId(), Map.of(itemId, BigDecimal.ZERO)).isSuccess());

        // Save (Ready) -> SUSPEND_PICKING
        Result<Order> suspended = repository.saveSuspendPicking(draft.getId(), Map.of(itemId, new BigDecimal("3")));
        assertTrue(suspended.isSuccess());
        assertEquals(HhtPickingStatus.SUSPEND_PICKING, suspended.getData().getPickingSession().getHhtStatus());
        assertEquals(FulfillmentStatus.READY_FOR_PICKUP, suspended.getData().getFulfillmentStatus());

        // Revert to Draft -> DRAFT
        Result<Order> reverted = repository.revertToDraft(draft.getId());
        assertTrue(reverted.isSuccess());
        assertEquals(HhtPickingStatus.DRAFT, reverted.getData().getPickingSession().getHhtStatus());

        // Save again -> Complete Order -> COMPLETED + PAID
        assertTrue(repository.saveSuspendPicking(draft.getId(), Map.of(itemId, new BigDecimal("3"))).isSuccess());
        Result<Order> completedResult = repository.completeOrder(draft.getId(), "6LDN", "2608101UFFD2D7");
        assertTrue(completedResult.isSuccess());

        Order completed = completedResult.getData();
        assertEquals(HhtPickingStatus.COMPLETED, completed.getPickingSession().getHhtStatus());
        assertEquals(OrderStatus.COMPLETED, completed.getOrderStatus());
        assertEquals(FulfillmentStatus.FULFILLED, completed.getFulfillmentStatus());
        assertEquals(PaymentStatus.PAID, completed.getPaymentStatus());
        assertEquals("6LDN", completed.getPickingSession().getInvoiceNo());
        assertNotNull(completed.getCompletedAtIso());

        // Terminal lock check
        assertFalse(repository.revertToDraft(completed.getId()).isSuccess());
        assertFalse(repository.deleteOrder(completed.getId()).isSuccess());
    }

    @Test
    public void deleteOrder_enforcesCancelGuardAcrossStates() {
        Order activeOrder = repository.findOrderByNumber("2608101UFFD2D7").getData();
        Result<Void> blocked = repository.deleteOrder(activeOrder.getId());
        assertFalse(blocked.isSuccess());
        assertTrue(blocked.getErrorMessage().contains("Cancelled"));

        Order cancelledPending = repository.findOrderByNumber("2608109CANCEL1").getData();
        assertTrue(repository.deleteOrder(cancelledPending.getId()).isSuccess());
        assertFalse(repository.findOrderByNumber("2608109CANCEL1").isSuccess());

        Order cancelledSuspend = repository.findOrderByNumber("2608117SUSP002").getData();
        assertTrue(repository.deleteOrder(cancelledSuspend.getId()).isSuccess());
    }
}
