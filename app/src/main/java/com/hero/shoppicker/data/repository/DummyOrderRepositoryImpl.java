package com.hero.shoppicker.data.repository;

import com.hero.shoppicker.data.seed.DummyOrderSeeder;
import com.hero.shoppicker.domain.model.DashboardSummary;
import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.FulfillmentStatus;
import com.hero.shoppicker.domain.model.HhtPickingSession;
import com.hero.shoppicker.domain.model.HhtPickingStatus;
import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.domain.model.OrderItem;
import com.hero.shoppicker.domain.model.OrderStatus;
import com.hero.shoppicker.domain.model.PaymentStatus;
import com.hero.shoppicker.domain.model.Result;
import com.hero.shoppicker.domain.repository.OrderRepository;
import com.hero.shoppicker.domain.validator.OrderActionValidator;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Thread-safe stateful in-memory repository simulating ERP order lifecycle for Phase 1.
 */
public final class DummyOrderRepositoryImpl implements OrderRepository {
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
    private final Object lock = new Object();
    private final Map<String, Order> orderStore = new LinkedHashMap<>();

    public DummyOrderRepositoryImpl() {
        resetToSeedData();
    }

    @Override
    public Result<List<Order>> getOrders() {
        synchronized (lock) {
            List<Order> list = new ArrayList<>(orderStore.values());
            list.sort(Comparator.comparingInt((Order o) -> priorityWeight(o.getPickingSession().getHhtStatus()))
                    .thenComparing(Order::getOrderedAtIso, Comparator.reverseOrder()));
            return Result.success(list);
        }
    }

    @Override
    public Result<Order> getOrderById(String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            return Result.error("Order ID tidak valid.");
        }
        synchronized (lock) {
            Order order = orderStore.get(orderId);
            if (order == null) {
                return Result.error("Order tidak ditemukan atau sudah dihapus.");
            }
            return Result.success(order);
        }
    }

    @Override
    public Result<Order> findOrderByNumber(String orderNumber) {
        if (orderNumber == null || orderNumber.trim().isEmpty()) {
            return Result.error("Nomor pesanan wajib diisi.");
        }
        String query = orderNumber.trim();
        synchronized (lock) {
            for (Order order : orderStore.values()) {
                if (order.getOrderNumber().equalsIgnoreCase(query)) {
                    return Result.success(order);
                }
            }
            return Result.error("Order No \"" + query + "\" tidak ditemukan.");
        }
    }

    @Override
    public Result<DashboardSummary> getDashboardSummary() {
        synchronized (lock) {
            int pending = 0;
            int draft = 0;
            int suspendPicking = 0;
            int completed = 0;
            for (Order order : orderStore.values()) {
                HhtPickingStatus status = order.getPickingSession().getHhtStatus();
                if (status == HhtPickingStatus.PENDING) {
                    pending++;
                } else if (status == HhtPickingStatus.DRAFT) {
                    draft++;
                } else if (status == HhtPickingStatus.SUSPEND_PICKING) {
                    suspendPicking++;
                } else if (status == HhtPickingStatus.COMPLETED) {
                    completed++;
                }
            }
            return Result.success(new DashboardSummary(pending, draft, suspendPicking, completed));
        }
    }

    @Override
    public Result<Order> createOrder(String orderId, DeviceConfig deviceConfig) {
        synchronized (lock) {
            Order existing = orderStore.get(orderId);
            Result<Void> validation = OrderActionValidator.validateCanCreateOrder(existing, deviceConfig);
            if (!validation.isSuccess()) {
                return Result.error(validation.getErrorMessage());
            }

            String now = nowIso();
            List<OrderItem> initializedItems = new ArrayList<>(existing.getItems().size());
            for (OrderItem item : existing.getItems()) {
                // Default shippedQty = orderedQty upon claiming so operator only adjusts exceptions.
                initializedItems.add(item.withShippedQty(item.getQuantity(), FulfillmentStatus.FULFILLED, now));
            }

            HhtPickingSession claimedSession = existing.getPickingSession().withClaimed(
                    deviceConfig.getMachineNumber(),
                    deviceConfig.getCashierId(),
                    deviceConfig.getCashierName()
            );

            Order updated = existing.toBuilder()
                    .fulfillmentStatus(FulfillmentStatus.PARTIAL)
                    .items(initializedItems)
                    .pickingSession(claimedSession)
                    .updatedAtIso(now)
                    .updatedBy(deviceConfig.getCashierId())
                    .build();

            orderStore.put(orderId, updated);
            return Result.success(updated);
        }
    }

    @Override
    public Result<Order> saveAsDraft(String orderId, Map<String, BigDecimal> shippedQtyByItemId) {
        synchronized (lock) {
            Order existing = orderStore.get(orderId);
            Result<Void> validation = OrderActionValidator.validateShippedQtyMap(existing, shippedQtyByItemId, false);
            if (!validation.isSuccess()) {
                return Result.error(validation.getErrorMessage());
            }

            String now = nowIso();
            List<OrderItem> updatedItems = applyShippedQuantities(existing, shippedQtyByItemId, now);

            Order updated = existing.toBuilder()
                    .fulfillmentStatus(FulfillmentStatus.PARTIAL)
                    .items(updatedItems)
                    .pickingSession(existing.getPickingSession().withStatus(HhtPickingStatus.DRAFT))
                    .updatedAtIso(now)
                    .build();

            orderStore.put(orderId, updated);
            return Result.success(updated);
        }
    }

    @Override
    public Result<Order> saveSuspendPicking(String orderId, Map<String, BigDecimal> shippedQtyByItemId) {
        synchronized (lock) {
            Order existing = orderStore.get(orderId);
            Result<Void> validation = OrderActionValidator.validateShippedQtyMap(existing, shippedQtyByItemId, true);
            if (!validation.isSuccess()) {
                return Result.error(validation.getErrorMessage());
            }

            String now = nowIso();
            List<OrderItem> updatedItems = applyShippedQuantities(existing, shippedQtyByItemId, now);

            Order updated = existing.toBuilder()
                    .fulfillmentStatus(FulfillmentStatus.READY_FOR_PICKUP)
                    .items(updatedItems)
                    .pickingSession(existing.getPickingSession().withStatus(HhtPickingStatus.SUSPEND_PICKING))
                    .updatedAtIso(now)
                    .build();

            orderStore.put(orderId, updated);
            return Result.success(updated);
        }
    }

    @Override
    public Result<Order> revertToDraft(String orderId) {
        synchronized (lock) {
            Order existing = orderStore.get(orderId);
            Result<Void> validation = OrderActionValidator.validateCanRevertToDraft(existing);
            if (!validation.isSuccess()) {
                return Result.error(validation.getErrorMessage());
            }

            String now = nowIso();
            Order updated = existing.toBuilder()
                    .fulfillmentStatus(FulfillmentStatus.PARTIAL)
                    .pickingSession(existing.getPickingSession().withStatus(HhtPickingStatus.DRAFT))
                    .updatedAtIso(now)
                    .build();

            orderStore.put(orderId, updated);
            return Result.success(updated);
        }
    }

    @Override
    public Result<Order> completeOrder(String orderId, String invoiceNo, String cardNo) {
        synchronized (lock) {
            Order existing = orderStore.get(orderId);
            Result<OrderActionValidator.CompleteHandoverInput> validation =
                    OrderActionValidator.validateCompleteHandover(existing, invoiceNo, cardNo);
            if (!validation.isSuccess()) {
                return Result.error(validation.getErrorMessage());
            }

            OrderActionValidator.CompleteHandoverInput input = validation.getData();
            String now = nowIso();
            Order updated = existing.toBuilder()
                    .orderStatus(OrderStatus.COMPLETED)
                    .fulfillmentStatus(FulfillmentStatus.FULFILLED)
                    .paymentStatus(PaymentStatus.PAID)
                    .paidAtIso(now)
                    .completedAtIso(now)
                    .updatedAtIso(now)
                    .pickingSession(existing.getPickingSession().withCompleted(
                            input.getInvoiceNo(),
                            input.getCardNo()
                    ))
                    .build();

            orderStore.put(orderId, updated);
            return Result.success(updated);
        }
    }

    @Override
    public Result<Void> deleteOrder(String orderId) {
        synchronized (lock) {
            Order existing = orderStore.get(orderId);
            Result<Void> validation = OrderActionValidator.validateCanDelete(existing);
            if (!validation.isSuccess()) {
                return Result.error(validation.getErrorMessage());
            }
            orderStore.remove(orderId);
            return Result.success(null);
        }
    }

    @Override
    public void resetToSeedData() {
        synchronized (lock) {
            orderStore.clear();
            for (Order order : DummyOrderSeeder.createInitialOrders()) {
                orderStore.put(order.getId(), order);
            }
        }
    }

    private static List<OrderItem> applyShippedQuantities(
            Order existing,
            Map<String, BigDecimal> shippedQtyByItemId,
            String updatedAtIso
    ) {
        List<OrderItem> updatedItems = new ArrayList<>(existing.getItems().size());
        for (OrderItem item : existing.getItems()) {
            BigDecimal newShipped = shippedQtyByItemId.getOrDefault(item.getId(), item.getShippedQty());
            FulfillmentStatus itemStatus;
            if (newShipped.compareTo(BigDecimal.ZERO) <= 0) {
                itemStatus = FulfillmentStatus.UNFULFILLED;
            } else if (newShipped.compareTo(item.getQuantity()) < 0) {
                itemStatus = FulfillmentStatus.PARTIAL;
            } else {
                itemStatus = FulfillmentStatus.FULFILLED;
            }
            updatedItems.add(item.withShippedQty(newShipped, itemStatus, updatedAtIso));
        }
        return updatedItems;
    }

    private static int priorityWeight(HhtPickingStatus status) {
        switch (status) {
            case SUSPEND_PICKING:
                return 0;
            case DRAFT:
                return 1;
            case PENDING:
                return 2;
            case COMPLETED:
            default:
                return 3;
        }
    }

    private static String nowIso() {
        return OffsetDateTime.now(ZoneOffset.ofHours(7)).format(ISO_FORMATTER);
    }
}
