package com.hero.shoppicker.domain.validator;

import com.hero.shoppicker.domain.model.Result;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class DeviceConfigValidatorTest {

    @Test
    public void validateMachineNumber_acceptsValidAndNormalizesUppercase() {
        Result<String> result = DeviceConfigValidator.validateMachineNumber(" 0112hht01 ");
        assertTrue(result.isSuccess());
        assertEquals("0112HHT01", result.getData());
    }

    @Test
    public void validateMachineNumber_rejectsInvalidFormats() {
        assertFalse(DeviceConfigValidator.validateMachineNumber("").isSuccess());
        assertFalse(DeviceConfigValidator.validateMachineNumber("0112POS01").isSuccess());
        assertFalse(DeviceConfigValidator.validateMachineNumber("112HHT01").isSuccess());
        assertFalse(DeviceConfigValidator.validateMachineNumber("0112HHT1").isSuccess());
        assertFalse(DeviceConfigValidator.validateMachineNumber("0112HHT100").isSuccess());
    }

    @Test
    public void validateCashier_acceptsValidAndRejectsBlank() {
        Result<String> valid = DeviceConfigValidator.validateCashier(" 168 ", "secret");
        assertTrue(valid.isSuccess());
        assertEquals("168", valid.getData());

        assertFalse(DeviceConfigValidator.validateCashier("", "secret").isSuccess());
        assertFalse(DeviceConfigValidator.validateCashier("168", "").isSuccess());
        assertFalse(DeviceConfigValidator.validateCashier("168 IVAN", "secret").isSuccess());
    }

    @Test
    public void validateLoginCredentials_requiresExactFourDigitStoreCode() {
        assertTrue(DeviceConfigValidator.validateLoginCredentials("0112", "admin.0112", "hero123").isSuccess());
        assertFalse(DeviceConfigValidator.validateLoginCredentials("112", "admin.0112", "hero123").isSuccess());
        assertFalse(DeviceConfigValidator.validateLoginCredentials("ABCD", "admin.0112", "hero123").isSuccess());
        assertFalse(DeviceConfigValidator.validateLoginCredentials("0112", "", "hero123").isSuccess());
        assertFalse(DeviceConfigValidator.validateLoginCredentials("0112", "admin.0112", "").isSuccess());
    }
}
