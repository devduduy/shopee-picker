package com.hero.shoppicker.presentation.settings;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.Result;
import com.hero.shoppicker.domain.model.UserSession;
import com.hero.shoppicker.domain.repository.AuthRepository;
import com.hero.shoppicker.domain.repository.DeviceConfigRepository;
import com.hero.shoppicker.domain.validator.DeviceConfigValidator;
import com.hero.shoppicker.presentation.common.UiEvent;

/**
 * Manages validation and persistence of active HHT Machine Number and Cashier assignment.
 */
public final class DeviceSettingsViewModel extends ViewModel {
    private final AuthRepository authRepository;
    private final DeviceConfigRepository deviceConfigRepository;

    private final MutableLiveData<DeviceConfig> currentConfig = new MutableLiveData<>();
    private final MutableLiveData<String> storePrefix = new MutableLiveData<>("0112");
    private final MutableLiveData<String> machineError = new MutableLiveData<>();
    private final MutableLiveData<String> cashierIdError = new MutableLiveData<>();
    private final MutableLiveData<String> cashierPasswordError = new MutableLiveData<>();
    private final MutableLiveData<UiEvent<String>> messageEvent = new MutableLiveData<>();

    public DeviceSettingsViewModel(
            AuthRepository authRepository,
            DeviceConfigRepository deviceConfigRepository
    ) {
        this.authRepository = authRepository;
        this.deviceConfigRepository = deviceConfigRepository;
    }

    public LiveData<DeviceConfig> getCurrentConfig() {
        return currentConfig;
    }

    public LiveData<String> getStorePrefix() {
        return storePrefix;
    }

    public LiveData<String> getMachineError() {
        return machineError;
    }

    public LiveData<String> getCashierIdError() {
        return cashierIdError;
    }

    public LiveData<String> getCashierPasswordError() {
        return cashierPasswordError;
    }

    public LiveData<UiEvent<String>> getMessageEvent() {
        return messageEvent;
    }

    public void loadSettings() {
        UserSession session = authRepository.getCurrentSession();
        if (session != null) {
            storePrefix.setValue(session.getStoreCode());
        }
        currentConfig.setValue(deviceConfigRepository.getDeviceConfig());
    }

    public String previewCashierName(String cashierId) {
        if (cashierId == null || cashierId.trim().isEmpty()) {
            return null;
        }
        return deviceConfigRepository.resolveCashierName(cashierId);
    }

    public void saveConfig(String rawMachineNumber, String rawCashierId, String rawCashierPassword) {
        machineError.setValue(null);
        cashierIdError.setValue(null);
        cashierPasswordError.setValue(null);

        Result<String> machineCheck = DeviceConfigValidator.validateMachineNumber(rawMachineNumber);
        if (!machineCheck.isSuccess()) {
            machineError.setValue(machineCheck.getErrorMessage());
        }

        Result<String> cashierCheck = DeviceConfigValidator.validateCashier(rawCashierId, rawCashierPassword);
        if (!cashierCheck.isSuccess()) {
            if (rawCashierId == null || rawCashierId.trim().isEmpty()
                    || !rawCashierId.trim().matches("^[A-Za-z0-9]{1,20}$")) {
                cashierIdError.setValue(cashierCheck.getErrorMessage());
            } else {
                cashierPasswordError.setValue(cashierCheck.getErrorMessage());
            }
        }

        if (!machineCheck.isSuccess() || !cashierCheck.isSuccess()) {
            return;
        }

        Result<DeviceConfig> saved = deviceConfigRepository.saveDeviceConfig(
                machineCheck.getData(),
                rawCashierId,
                rawCashierPassword
        );
        if (saved.isSuccess()) {
            currentConfig.setValue(saved.getData());
            messageEvent.setValue(new UiEvent<>(
                    "Konfigurasi tersimpan: " + saved.getData().getMachineNumber()
                            + " • " + saved.getData().getCashierDisplay()
            ));
        } else {
            machineError.setValue(saved.getErrorMessage());
        }
    }

    public void resetConfig() {
        deviceConfigRepository.clearDeviceConfig();
        currentConfig.setValue(null);
        messageEvent.setValue(new UiEvent<>("Konfigurasi HHT telah di-reset untuk pergantian shift."));
    }
}
