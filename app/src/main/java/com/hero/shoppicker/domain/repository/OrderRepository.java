package com.hero.shoppicker.domain.repository;

import com.hero.shoppicker.domain.model.DashboardSummary;
import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.domain.model.Result;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Contract for marketplace order retrieval and HHT picking state transitions.
 * Phase 1 is backed by an in-memory dummy store; Phase 2 swaps in a REST/Room implementation.
 */
public interface OrderRepository {
    Result<List<Order>> getOrders();

    Result<Order> getOrderById(String orderId);

    Result<Order> findOrderByNumber(String orderNumber);

    Result<DashboardSummary> getDashboardSummary();

    Result<Order> createOrder(String orderId, DeviceConfig deviceConfig);

    Result<Order> saveAsDraft(String orderId, Map<String, BigDecimal> shippedQtyByItemId);

    Result<Order> saveSuspendPicking(String orderId, Map<String, BigDecimal> shippedQtyByItemId);

    Result<Order> revertToDraft(String orderId);

    Result<Order> completeOrder(String orderId, String invoiceNo, String cardNo);

    Result<Void> deleteOrder(String orderId);

    void resetToSeedData();
}
