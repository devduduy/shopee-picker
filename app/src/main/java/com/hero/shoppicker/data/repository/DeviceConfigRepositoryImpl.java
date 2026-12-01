package com.hero.shoppicker.data.repository;

import com.hero.shoppicker.data.local.SessionPreferences;
import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.Result;
import com.hero.shoppicker.domain.repository.DeviceConfigRepository;
import com.hero.shoppicker.domain.validator.DeviceConfigValidator;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * SharedPreferences-backed implementation for active HHT Machine Number and Cashier configuration.
 */
public final class DeviceConfigRepositoryImpl implements DeviceConfigRepository {
    private static final Map<String, String> CASHIER_DIRECTORY = new HashMap<>();

    static {
        CASHIER_DIRECTORY.put("168", "IVAN");
        CASHIER_DIRECTORY.put("102", "SITI RAHMA");
        CASHIER_DIRECTORY.put("169", "SITI");
    }

    private final SessionPreferences preferences;

    public DeviceConfigRepositoryImpl(SessionPreferences preferences) {
        this.preferences = preferences;
    }

    @Override
    public DeviceConfig getDeviceConfig() {
        return preferences.getDeviceConfig();
    }

    @Override
    public Result<DeviceConfig> saveDeviceConfig(String machineNumber, String cashierId, String cashierPassword) {
        Result<String> machineResult = DeviceConfigValidator.validateMachineNumber(machineNumber);
        if (!machineResult.isSuccess()) {
            return Result.error(machineResult.getErrorMessage());
        }

        Result<String> cashierResult = DeviceConfigValidator.validateCashier(cashierId, cashierPassword);
        if (!cashierResult.isSuccess()) {
            return Result.error(cashierResult.getErrorMessage());
        }

        String normalizedCashierId = cashierResult.getData().toUpperCase(Locale.ROOT);
        String cashierName = resolveCashierName(normalizedCashierId);
        String nowIso = OffsetDateTime.now(ZoneOffset.ofHours(7)).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        DeviceConfig config = new DeviceConfig(
                machineResult.getData(),
                normalizedCashierId,
                cashierName,
                nowIso
        );
        preferences.saveDeviceConfig(config);
        return Result.success(config);
    }

    @Override
    public String resolveCashierName(String cashierId) {
        if (cashierId == null || cashierId.trim().isEmpty()) {
            return "-";
        }
        String key = cashierId.trim().toUpperCase(Locale.ROOT);
        return CASHIER_DIRECTORY.getOrDefault(key, "CASHIER #" + key);
    }

    @Override
    public void clearDeviceConfig() {
        preferences.clearDeviceConfig();
    }
}
