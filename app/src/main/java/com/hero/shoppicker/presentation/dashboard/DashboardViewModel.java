package com.hero.shoppicker.presentation.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.hero.shoppicker.domain.model.DashboardSummary;
import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.HhtPickingStatus;
import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.domain.model.Result;
import com.hero.shoppicker.domain.model.UserSession;
import com.hero.shoppicker.domain.repository.AuthRepository;
import com.hero.shoppicker.domain.repository.DeviceConfigRepository;
import com.hero.shoppicker.domain.repository.OrderRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides Dashboard operator banner, active POS status, KPI counts, and top priority orders.
 */
public final class DashboardViewModel extends ViewModel {
    private final AuthRepository authRepository;
    private final DeviceConfigRepository deviceConfigRepository;
    private final OrderRepository orderRepository;

    private final MutableLiveData<UiState> uiState = new MutableLiveData<>();

    public DashboardViewModel(
            AuthRepository authRepository,
            DeviceConfigRepository deviceConfigRepository,
            OrderRepository orderRepository
    ) {
        this.authRepository = authRepository;
        this.deviceConfigRepository = deviceConfigRepository;
        this.orderRepository = orderRepository;
    }

    public LiveData<UiState> getUiState() {
        return uiState;
    }

    public void loadDashboard() {
        UserSession session = authRepository.getCurrentSession();
        DeviceConfig deviceConfig = deviceConfigRepository.getDeviceConfig();
        Result<DashboardSummary> summaryResult = orderRepository.getDashboardSummary();
        Result<List<Order>> ordersResult = orderRepository.getOrders();

        DashboardSummary summary = summaryResult.isSuccess()
                ? summaryResult.getData()
                : new DashboardSummary(0, 0, 0, 0);

        List<Order> priorityOrders = new ArrayList<>();
        if (ordersResult.isSuccess() && ordersResult.getData() != null) {
            for (Order order : ordersResult.getData()) {
                if (order.getPickingSession().getHhtStatus() != HhtPickingStatus.COMPLETED) {
                    priorityOrders.add(order);
                    if (priorityOrders.size() >= 3) {
                        break;
                    }
                }
            }
        }

        uiState.setValue(new UiState(session, deviceConfig, summary, priorityOrders));
    }

    public static final class UiState {
        private final UserSession session;
        private final DeviceConfig deviceConfig;
        private final DashboardSummary summary;
        private final List<Order> priorityOrders;

        public UiState(
                UserSession session,
                DeviceConfig deviceConfig,
                DashboardSummary summary,
                List<Order> priorityOrders
        ) {
            this.session = session;
            this.deviceConfig = deviceConfig;
            this.summary = summary;
            this.priorityOrders = priorityOrders;
        }

        public UserSession getSession() {
            return session;
        }

        public DeviceConfig getDeviceConfig() {
            return deviceConfig;
        }

        public DashboardSummary getSummary() {
            return summary;
        }

        public List<Order> getPriorityOrders() {
            return priorityOrders;
        }
    }
}
