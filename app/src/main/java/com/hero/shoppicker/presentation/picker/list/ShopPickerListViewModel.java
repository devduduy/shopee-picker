package com.hero.shoppicker.presentation.picker.list;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.HhtPickingStatus;
import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.domain.model.OrderItem;
import com.hero.shoppicker.domain.model.Result;
import com.hero.shoppicker.domain.repository.DeviceConfigRepository;
import com.hero.shoppicker.domain.repository.OrderRepository;
import com.hero.shoppicker.presentation.common.UiEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Manages Shop Picker queue filtering, Pending/Completed tabs, POS strip state, and barcode resi lookup.
 */
public final class ShopPickerListViewModel extends ViewModel {
    private final DeviceConfigRepository deviceConfigRepository;
    private final OrderRepository orderRepository;

    private final MutableLiveData<UiState> uiState = new MutableLiveData<>();
    private final MutableLiveData<UiEvent<Order>> openOrderEvent = new MutableLiveData<>();
    private final MutableLiveData<UiEvent<String>> feedbackEvent = new MutableLiveData<>();

    private int activeTab = ShopPickerListFragment.TAB_PENDING;
    private ShopPickerFilter activeFilter = ShopPickerFilter.ALL;
    private String searchQuery = "";

    public ShopPickerListViewModel(
            DeviceConfigRepository deviceConfigRepository,
            OrderRepository orderRepository
    ) {
        this.deviceConfigRepository = deviceConfigRepository;
        this.orderRepository = orderRepository;
    }

    public LiveData<UiState> getUiState() {
        return uiState;
    }

    public LiveData<UiEvent<Order>> getOpenOrderEvent() {
        return openOrderEvent;
    }

    public LiveData<UiEvent<String>> getFeedbackEvent() {
        return feedbackEvent;
    }

    public int getActiveTab() {
        return activeTab;
    }

    public ShopPickerFilter getActiveFilter() {
        return activeFilter;
    }

    public String getSearchQuery() {
        return searchQuery;
    }

    public void initializePreset(int initialTab, ShopPickerFilter initialFilter) {
        this.activeTab = initialTab;
        this.activeFilter = initialFilter != null ? initialFilter : ShopPickerFilter.ALL;
        refreshOrders();
    }

    public void setActiveTab(int tabIndex) {
        if (this.activeTab == tabIndex) {
            return;
        }
        this.activeTab = tabIndex;
        refreshOrders();
    }

    public void setFilter(ShopPickerFilter filter) {
        if (filter == null || this.activeFilter == filter) {
            return;
        }
        this.activeFilter = filter;
        refreshOrders();
    }

    public void setSearchQuery(String query) {
        String normalized = query == null ? "" : query.trim();
        if (this.searchQuery.equals(normalized)) {
            return;
        }
        this.searchQuery = normalized;
        refreshOrders();
    }

    public void resetFilters() {
        this.searchQuery = "";
        this.activeFilter = ShopPickerFilter.ALL;
        refreshOrders();
    }

    public void handleScanOrSearchSubmit(String rawQuery) {
        String query = rawQuery == null ? "" : rawQuery.trim();
        this.searchQuery = query;
        refreshOrders();

        if (query.isEmpty()) {
            return;
        }

        Result<Order> exactMatch = orderRepository.findOrderByNumber(query);
        if (exactMatch.isSuccess()) {
            openOrderEvent.setValue(new UiEvent<>(exactMatch.getData()));
        } else {
            UiState current = uiState.getValue();
            if (current != null && current.getOrders().size() == 1) {
                openOrderEvent.setValue(new UiEvent<>(current.getOrders().get(0)));
            } else if (current == null || current.getOrders().isEmpty()) {
                feedbackEvent.setValue(new UiEvent<>(exactMatch.getErrorMessage()));
            }
        }
    }

    public Result<Order> findOrderByExactNumber(String rawOrderNumber) {
        return orderRepository.findOrderByNumber(rawOrderNumber);
    }

    public void refreshOrders() {
        DeviceConfig config = deviceConfigRepository.getDeviceConfig();
        Result<List<Order>> ordersResult = orderRepository.getOrders();
        List<Order> allOrders = ordersResult.isSuccess() && ordersResult.getData() != null
                ? ordersResult.getData()
                : new ArrayList<>();

        int pendingTabCount = 0;
        int completedTabCount = 0;
        List<Order> filtered = new ArrayList<>();
        String lowerQuery = searchQuery.toLowerCase(Locale.ROOT);

        for (Order order : allOrders) {
            HhtPickingStatus status = order.getPickingSession().getHhtStatus();
            boolean isCompleted = status == HhtPickingStatus.COMPLETED;
            if (isCompleted) {
                completedTabCount++;
            } else {
                pendingTabCount++;
            }

            boolean matchesTab = (activeTab == ShopPickerListFragment.TAB_COMPLETED) == isCompleted;
            if (!matchesTab) {
                continue;
            }

            if (activeTab == ShopPickerListFragment.TAB_PENDING && !activeFilter.matches(status)) {
                continue;
            }

            if (!lowerQuery.isEmpty() && !matchesQuery(order, lowerQuery)) {
                continue;
            }

            filtered.add(order);
        }

        uiState.setValue(new UiState(
                config,
                activeTab,
                activeFilter,
                pendingTabCount,
                completedTabCount,
                filtered
        ));
    }

    private static boolean matchesQuery(Order order, String lowerQuery) {
        if (order.getOrderNumber().toLowerCase(Locale.ROOT).contains(lowerQuery)) {
            return true;
        }
        String invoiceNo = order.getPickingSession().getInvoiceNo();
        if (invoiceNo != null && invoiceNo.toLowerCase(Locale.ROOT).contains(lowerQuery)) {
            return true;
        }
        String courier = order.getPickingSession().getCourierService();
        if (courier != null && courier.toLowerCase(Locale.ROOT).contains(lowerQuery)) {
            return true;
        }
        for (OrderItem item : order.getItems()) {
            if (item.getProductNameSnapshot().toLowerCase(Locale.ROOT).contains(lowerQuery)
                    || item.getSkuSnapshot().toLowerCase(Locale.ROOT).contains(lowerQuery)
                    || item.getBarcode().toLowerCase(Locale.ROOT).contains(lowerQuery)) {
                return true;
            }
        }
        return false;
    }

    public static final class UiState {
        private final DeviceConfig deviceConfig;
        private final int activeTab;
        private final ShopPickerFilter activeFilter;
        private final int pendingTabCount;
        private final int completedTabCount;
        private final List<Order> orders;

        public UiState(
                DeviceConfig deviceConfig,
                int activeTab,
                ShopPickerFilter activeFilter,
                int pendingTabCount,
                int completedTabCount,
                List<Order> orders
        ) {
            this.deviceConfig = deviceConfig;
            this.activeTab = activeTab;
            this.activeFilter = activeFilter;
            this.pendingTabCount = pendingTabCount;
            this.completedTabCount = completedTabCount;
            this.orders = orders;
        }

        public DeviceConfig getDeviceConfig() {
            return deviceConfig;
        }

        public int getActiveTab() {
            return activeTab;
        }

        public ShopPickerFilter getActiveFilter() {
            return activeFilter;
        }

        public int getPendingTabCount() {
            return pendingTabCount;
        }

        public int getCompletedTabCount() {
            return completedTabCount;
        }

        public List<Order> getOrders() {
            return orders;
        }
    }
}
