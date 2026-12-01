package com.hero.shoppicker.domain.model;

import java.util.Objects;

/**
 * Active HHT POS terminal & assigned cashier configuration.
 */
public final class DeviceConfig {
    private final String machineNumber;
    private final String cashierId;
    private final String cashierName;
    private final String configuredAtIso;

    public DeviceConfig(
            String machineNumber,
            String cashierId,
            String cashierName,
            String configuredAtIso
    ) {
        this.machineNumber = Objects.requireNonNull(machineNumber, "machineNumber must not be null");
        this.cashierId = Objects.requireNonNull(cashierId, "cashierId must not be null");
        this.cashierName = Objects.requireNonNull(cashierName, "cashierName must not be null");
        this.configuredAtIso = Objects.requireNonNull(configuredAtIso, "configuredAtIso must not be null");
    }

    public String getMachineNumber() {
        return machineNumber;
    }

    public String getCashierId() {
        return cashierId;
    }

    public String getCashierName() {
        return cashierName;
    }

    public String getConfiguredAtIso() {
        return configuredAtIso;
    }

    public boolean isComplete() {
        return !machineNumber.trim().isEmpty() && !cashierId.trim().isEmpty();
    }

    public String getCashierDisplay() {
        if (cashierName.trim().isEmpty()) {
            return cashierId;
        }
        return cashierId + " - " + cashierName;
    }
}
