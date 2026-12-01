package com.hero.shoppicker.presentation.picker.detail;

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
import com.hero.shoppicker.domain.validator.OrderActionValidator;
import com.hero.shoppicker.presentation.common.UiEvent;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Coordinates picking state, stepper quantities, barcode verification, Poka-Yoke dialogs, and transitions.
 */
public final class OrderDetailViewModel extends ViewModel {
    private final DeviceConfigRepository deviceConfigRepository;
    private final OrderRepository orderRepository;

    private final MutableLiveData<Order> orderLiveData = new MutableLiveData<>();
    private final MutableLiveData<Map<String, BigDecimal>> draftQuantitiesLiveData = new MutableLiveData<>(new LinkedHashMap<>());
    private final MutableLiveData<ScanFeedback> scanFeedbackLiveData = new MutableLiveData<>();

    private final MutableLiveData<UiEvent<String>> missingDeviceConfigEvent = new MutableLiveData<>();
    private final MutableLiveData<UiEvent<List<String>>> confirmPartialSaveEvent = new MutableLiveData<>();
    private final MutableLiveData<UiEvent<String>> deleteBlockedEvent = new MutableLiveData<>();
    private final MutableLiveData<UiEvent<Order>> confirmDeleteEvent = new MutableLiveData<>();
    private final MutableLiveData<UiEvent<Order>> orderCompletedEvent = new MutableLiveData<>();
    private final MutableLiveData<UiEvent<String>> orderDeletedEvent = new MutableLiveData<>();
    private final MutableLiveData<UiEvent<String>> snackbarEvent = new MutableLiveData<>();
    private final MutableLiveData<UiEvent<String>> completeDialogErrorEvent = new MutableLiveData<>();

    private final Map<String, BigDecimal> draftQuantities = new LinkedHashMap<>();
    private String loadedOrderId;

    public OrderDetailViewModel(
            DeviceConfigRepository deviceConfigRepository,
            OrderRepository orderRepository
    ) {
        this.deviceConfigRepository = deviceConfigRepository;
        this.orderRepository = orderRepository;
    }

    public LiveData<Order> getOrder() {
        return orderLiveData;
    }

    public LiveData<Map<String, BigDecimal>> getDraftQuantities() {
        return draftQuantitiesLiveData;
    }

    public LiveData<ScanFeedback> getScanFeedback() {
        return scanFeedbackLiveData;
    }

    public LiveData<UiEvent<String>> getMissingDeviceConfigEvent() {
        return missingDeviceConfigEvent;
    }

    public LiveData<UiEvent<List<String>>> getConfirmPartialSaveEvent() {
        return confirmPartialSaveEvent;
    }

    public LiveData<UiEvent<String>> getDeleteBlockedEvent() {
        return deleteBlockedEvent;
    }

    public LiveData<UiEvent<Order>> getConfirmDeleteEvent() {
        return confirmDeleteEvent;
    }

    public LiveData<UiEvent<Order>> getOrderCompletedEvent() {
        return orderCompletedEvent;
    }

    public LiveData<UiEvent<String>> getOrderDeletedEvent() {
        return orderDeletedEvent;
    }

    public LiveData<UiEvent<String>> getSnackbarEvent() {
        return snackbarEvent;
    }

    public LiveData<UiEvent<String>> getCompleteDialogErrorEvent() {
        return completeDialogErrorEvent;
    }

    public void loadOrder(String orderId, boolean forceReloadFromRepo) {
        Result<Order> result = orderRepository.getOrderById(orderId);
        if (!result.isSuccess()) {
            snackbarEvent.setValue(new UiEvent<>(result.getErrorMessage()));
            return;
        }

        Order order = result.getData();
        boolean isSameDraftOrder = orderId.equals(loadedOrderId)
                && order.getPickingSession().getHhtStatus() == HhtPickingStatus.DRAFT
                && !draftQuantities.isEmpty()
                && !forceReloadFromRepo;

        loadedOrderId = orderId;
        if (!isSameDraftOrder) {
            syncDraftQuantitiesFromOrder(order);
        }
        orderLiveData.setValue(order);
        draftQuantitiesLiveData.setValue(new LinkedHashMap<>(draftQuantities));
    }

    public BigDecimal getCurrentQtyForItem(OrderItem item) {
        BigDecimal value = draftQuantities.get(item.getId());
        return value != null ? value : item.getShippedQty();
    }

    public void updateItemQuantity(String itemId, BigDecimal newQty) {
        Order current = orderLiveData.getValue();
        if (current == null || current.getPickingSession().getHhtStatus() != HhtPickingStatus.DRAFT) {
            return;
        }
        OrderItem target = findItemById(current, itemId);
        if (target == null) {
            return;
        }
        Result<BigDecimal> check = OrderActionValidator.validateShippedQty(target, newQty);
        if (!check.isSuccess()) {
            snackbarEvent.setValue(new UiEvent<>(check.getErrorMessage()));
            return;
        }
        draftQuantities.put(itemId, check.getData());
        draftQuantitiesLiveData.setValue(new LinkedHashMap<>(draftQuantities));
    }

    public void scanProductCode(String rawCode) {
        Order current = orderLiveData.getValue();
        if (current == null || current.getPickingSession().getHhtStatus() != HhtPickingStatus.DRAFT) {
            return;
        }

        Result<OrderItem> matchResult = OrderActionValidator.findItemByScanCode(current, rawCode);
        if (!matchResult.isSuccess()) {
            scanFeedbackLiveData.setValue(new ScanFeedback(false, matchResult.getErrorMessage(), -1));
            return;
        }

        OrderItem matched = matchResult.getData();
        BigDecimal currentQty = getCurrentQtyForItem(matched);
        if (currentQty.compareTo(matched.getQuantity()) >= 0) {
            scanFeedbackLiveData.setValue(new ScanFeedback(
                    false,
                    matched.getProductNameSnapshot() + " sudah terpenuhi ("
                            + OrderActionValidator.formatQty(currentQty) + "/"
                            + OrderActionValidator.formatQty(matched.getQuantity()) + ").",
                    indexOfItem(current, matched.getId())
            ));
            return;
        }

        BigDecimal incremented = currentQty.add(BigDecimal.ONE);
        if (incremented.compareTo(matched.getQuantity()) > 0) {
            incremented = matched.getQuantity();
        }
        draftQuantities.put(matched.getId(), incremented);
        draftQuantitiesLiveData.setValue(new LinkedHashMap<>(draftQuantities));

        scanFeedbackLiveData.setValue(new ScanFeedback(
                true,
                "Terverifikasi +1: " + matched.getProductNameSnapshot()
                        + " (" + OrderActionValidator.formatQty(incremented) + "/"
                        + OrderActionValidator.formatQty(matched.getQuantity()) + ")",
                indexOfItem(current, matched.getId())
        ));
    }

    public void createOrder() {
        Order current = orderLiveData.getValue();
        if (current == null) {
            return;
        }
        DeviceConfig config = deviceConfigRepository.getDeviceConfig();
        if (config == null || !config.isComplete()) {
            missingDeviceConfigEvent.setValue(new UiEvent<>(
                    "Machine Number dan Cashier belum diatur. Atur di Pengaturan HHT sebelum melakukan Create Order."
            ));
            return;
        }

        Result<Order> result = orderRepository.createOrder(current.getId(), config);
        if (result.isSuccess()) {
            applyUpdatedOrder(result.getData());
            snackbarEvent.setValue(new UiEvent<>(
                    "Order diklaim ke " + config.getMachineNumber() + " (" + config.getCashierDisplay() + ")"
            ));
        } else {
            snackbarEvent.setValue(new UiEvent<>(result.getErrorMessage()));
        }
    }

    public void saveAsDraft() {
        Order current = orderLiveData.getValue();
        if (current == null) {
            return;
        }
        Result<Order> result = orderRepository.saveAsDraft(current.getId(), new LinkedHashMap<>(draftQuantities));
        if (result.isSuccess()) {
            applyUpdatedOrder(result.getData());
            snackbarEvent.setValue(new UiEvent<>("Progress picking disimpan sebagai Draft."));
        } else {
            snackbarEvent.setValue(new UiEvent<>(result.getErrorMessage()));
        }
    }

    public void requestSaveReady() {
        Order current = orderLiveData.getValue();
        if (current == null) {
            return;
        }
        Result<Void> validation = OrderActionValidator.validateShippedQtyMap(current, draftQuantities, true);
        if (!validation.isSuccess()) {
            snackbarEvent.setValue(new UiEvent<>(validation.getErrorMessage()));
            return;
        }

        if (OrderActionValidator.hasPartialPicking(current, draftQuantities)) {
            List<String> missing = OrderActionValidator.findPartialItemDescriptions(current, draftQuantities);
            confirmPartialSaveEvent.setValue(new UiEvent<>(missing));
            return;
        }

        confirmSaveReady();
    }

    public void confirmSaveReady() {
        Order current = orderLiveData.getValue();
        if (current == null) {
            return;
        }
        Result<Order> result = orderRepository.saveSuspendPicking(current.getId(), new LinkedHashMap<>(draftQuantities));
        if (result.isSuccess()) {
            applyUpdatedOrder(result.getData());
            snackbarEvent.setValue(new UiEvent<>("Order siap diserahkan ke driver (Suspend Picking)."));
        } else {
            snackbarEvent.setValue(new UiEvent<>(result.getErrorMessage()));
        }
    }

    public void revertToDraft() {
        Order current = orderLiveData.getValue();
        if (current == null) {
            return;
        }
        Result<Order> result = orderRepository.revertToDraft(current.getId());
        if (result.isSuccess()) {
            applyUpdatedOrder(result.getData());
            snackbarEvent.setValue(new UiEvent<>("Status order dikembalikan ke Draft."));
        } else {
            snackbarEvent.setValue(new UiEvent<>(result.getErrorMessage()));
        }
    }

    public void completeOrder(String invoiceNo, String cardNo) {
        Order current = orderLiveData.getValue();
        if (current == null) {
            return;
        }
        Result<Order> result = orderRepository.completeOrder(current.getId(), invoiceNo, cardNo);
        if (result.isSuccess()) {
            applyUpdatedOrder(result.getData());
            orderCompletedEvent.setValue(new UiEvent<>(result.getData()));
        } else {
            completeDialogErrorEvent.setValue(new UiEvent<>(result.getErrorMessage()));
        }
    }

    public void requestDeleteOrder() {
        Order current = orderLiveData.getValue();
        if (current == null) {
            return;
        }
        Result<Void> guard = OrderActionValidator.validateCanDelete(current);
        if (!guard.isSuccess()) {
            deleteBlockedEvent.setValue(new UiEvent<>(guard.getErrorMessage()));
            return;
        }
        confirmDeleteEvent.setValue(new UiEvent<>(current));
    }

    public void confirmDeleteOrder() {
        Order current = orderLiveData.getValue();
        if (current == null) {
            return;
        }
        Result<Void> result = orderRepository.deleteOrder(current.getId());
        if (result.isSuccess()) {
            orderDeletedEvent.setValue(new UiEvent<>(current.getOrderNumber()));
        } else {
            deleteBlockedEvent.setValue(new UiEvent<>(result.getErrorMessage()));
        }
    }

    public BigDecimal getDraftTotalPickedQty() {
        Order current = orderLiveData.getValue();
        if (current == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderItem item : current.getItems()) {
            sum = sum.add(getCurrentQtyForItem(item));
        }
        return sum;
    }

    private void applyUpdatedOrder(Order updated) {
        syncDraftQuantitiesFromOrder(updated);
        orderLiveData.setValue(updated);
        draftQuantitiesLiveData.setValue(new LinkedHashMap<>(draftQuantities));
    }

    private void syncDraftQuantitiesFromOrder(Order order) {
        draftQuantities.clear();
        for (OrderItem item : order.getItems()) {
            draftQuantities.put(item.getId(), item.getShippedQty());
        }
    }

    private static OrderItem findItemById(Order order, String itemId) {
        for (OrderItem item : order.getItems()) {
            if (item.getId().equals(itemId)) {
                return item;
            }
        }
        return null;
    }

    private static int indexOfItem(Order order, String itemId) {
        List<OrderItem> items = order.getItems();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equals(itemId)) {
                return i;
            }
        }
        return -1;
    }

    public static final class ScanFeedback {
        private final boolean success;
        private final String message;
        private final int matchedPosition;

        public ScanFeedback(boolean success, String message, int matchedPosition) {
            this.success = success;
            this.message = message;
            this.matchedPosition = matchedPosition;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public int getMatchedPosition() {
            return matchedPosition;
        }
    }
}
