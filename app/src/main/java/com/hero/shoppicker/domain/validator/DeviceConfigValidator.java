package com.hero.shoppicker.domain.validator;

import com.hero.shoppicker.domain.model.Result;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Pure validation rules for Login credentials and HHT Device / Cashier setup.
 */
public final class DeviceConfigValidator {
    public static final String MACHINE_NUMBER_REGEX = "^[0-9]{4}HHT[0-9]{2}$";
    private static final Pattern MACHINE_NUMBER_PATTERN = Pattern.compile(MACHINE_NUMBER_REGEX);
    private static final Pattern STORE_CODE_PATTERN = Pattern.compile("^[0-9]{4}$");
    private static final Pattern CASHIER_ID_PATTERN = Pattern.compile("^[A-Za-z0-9]{1,20}$");

    private DeviceConfigValidator() {
    }

    public static String normalizeMachineNumber(String rawMachineNumber) {
        if (rawMachineNumber == null) {
            return "";
        }
        return rawMachineNumber.trim().toUpperCase(Locale.ROOT);
    }

    public static Result<String> validateMachineNumber(String rawMachineNumber) {
        String normalized = normalizeMachineNumber(rawMachineNumber);
        if (normalized.isEmpty()) {
            return Result.error("Machine Number wajib diisi (contoh: 0112HHT01).");
        }
        if (!MACHINE_NUMBER_PATTERN.matcher(normalized).matches()) {
            return Result.error("Format Machine Number wajib xxxxHHTyy (4 digit toko + HHT + 2 digit urut, contoh: 0112HHT01).");
        }
        return Result.success(normalized);
    }

    public static Result<String> validateCashier(String rawCashierId, String rawCashierPassword) {
        String cashierId = rawCashierId == null ? "" : rawCashierId.trim();
        if (cashierId.isEmpty()) {
            return Result.error("Cashier ID wajib diisi.");
        }
        if (!CASHIER_ID_PATTERN.matcher(cashierId).matches()) {
            return Result.error("Cashier ID hanya boleh berisi huruf/angka tanpa spasi.");
        }
        if (rawCashierPassword == null || rawCashierPassword.trim().isEmpty()) {
            return Result.error("Cashier Password wajib diisi.");
        }
        return Result.success(cashierId);
    }

    public static Result<String> validateStoreCode(String rawStoreCode) {
        String storeCode = rawStoreCode == null ? "" : rawStoreCode.trim();
        if (storeCode.isEmpty()) {
            return Result.error("Store Code wajib diisi.");
        }
        if (!STORE_CODE_PATTERN.matcher(storeCode).matches()) {
            return Result.error("Store Code wajib tepat 4 digit angka (contoh: 0112).");
        }
        return Result.success(storeCode);
    }

    public static Result<Void> validateLoginCredentials(String rawStoreCode, String rawUsername, String rawPassword) {
        Result<String> storeResult = validateStoreCode(rawStoreCode);
        if (!storeResult.isSuccess()) {
            return Result.error(storeResult.getErrorMessage());
        }
        if (rawUsername == null || rawUsername.trim().isEmpty()) {
            return Result.error("Username wajib diisi.");
        }
        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            return Result.error("Password wajib diisi.");
        }
        return Result.success(null);
    }
}
