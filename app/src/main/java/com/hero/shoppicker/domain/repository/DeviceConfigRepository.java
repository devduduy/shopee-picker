package com.hero.shoppicker.domain.repository;

import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.Result;

/**
 * Contract for persisting active HHT Machine Number and Cashier assignment.
 */
public interface DeviceConfigRepository {
    DeviceConfig getDeviceConfig();

    Result<DeviceConfig> saveDeviceConfig(String machineNumber, String cashierId, String cashierPassword);

    String resolveCashierName(String cashierId);

    void clearDeviceConfig();
}
