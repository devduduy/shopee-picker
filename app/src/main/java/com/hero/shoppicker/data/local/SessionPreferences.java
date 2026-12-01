package com.hero.shoppicker.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.UserSession;

/**
 * Local SharedPreferences wrapper storing operator login session and HHT device/cashier settings.
 */
public final class SessionPreferences {
    private static final String PREF_NAME = "hero_shop_picker_prefs";

    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_ROLE = "role";
    private static final String KEY_STORE_ID = "store_id";
    private static final String KEY_STORE_CODE = "store_code";
    private static final String KEY_STORE_NAME = "store_name";
    private static final String KEY_LOGGED_IN_AT = "logged_in_at";

    private static final String KEY_MACHINE_NUMBER = "machine_number";
    private static final String KEY_CASHIER_ID = "cashier_id";
    private static final String KEY_CASHIER_NAME = "cashier_name";
    private static final String KEY_CONFIGURED_AT = "configured_at";

    private final SharedPreferences prefs;

    public SessionPreferences(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveUserSession(UserSession session) {
        prefs.edit()
                .putString(KEY_USER_ID, session.getUserId())
                .putString(KEY_USERNAME, session.getUsername())
                .putString(KEY_FULL_NAME, session.getFullName())
                .putString(KEY_ROLE, session.getRole())
                .putString(KEY_STORE_ID, session.getStoreId())
                .putString(KEY_STORE_CODE, session.getStoreCode())
                .putString(KEY_STORE_NAME, session.getStoreName())
                .putString(KEY_LOGGED_IN_AT, session.getLoggedInAtIso())
                .apply();
    }

    public UserSession getUserSession() {
        String username = prefs.getString(KEY_USERNAME, null);
        String storeCode = prefs.getString(KEY_STORE_CODE, null);
        if (username == null || username.trim().isEmpty() || storeCode == null || storeCode.trim().isEmpty()) {
            return null;
        }
        return new UserSession(
                nonEmpty(prefs.getString(KEY_USER_ID, null), "usr-0112-01"),
                username,
                nonEmpty(prefs.getString(KEY_FULL_NAME, null), username),
                nonEmpty(prefs.getString(KEY_ROLE, null), "Online Store Admin"),
                nonEmpty(prefs.getString(KEY_STORE_ID, null), "11111111-1111-1111-1111-000000000112"),
                storeCode,
                nonEmpty(prefs.getString(KEY_STORE_NAME, null), "Hero Store " + storeCode),
                nonEmpty(prefs.getString(KEY_LOGGED_IN_AT, null), "")
        );
    }

    public void clearUserSession() {
        prefs.edit()
                .remove(KEY_USER_ID)
                .remove(KEY_USERNAME)
                .remove(KEY_FULL_NAME)
                .remove(KEY_ROLE)
                .remove(KEY_STORE_ID)
                .remove(KEY_STORE_CODE)
                .remove(KEY_STORE_NAME)
                .remove(KEY_LOGGED_IN_AT)
                .apply();
    }

    public void saveDeviceConfig(DeviceConfig config) {
        prefs.edit()
                .putString(KEY_MACHINE_NUMBER, config.getMachineNumber())
                .putString(KEY_CASHIER_ID, config.getCashierId())
                .putString(KEY_CASHIER_NAME, config.getCashierName())
                .putString(KEY_CONFIGURED_AT, config.getConfiguredAtIso())
                .apply();
    }

    public DeviceConfig getDeviceConfig() {
        String machineNumber = prefs.getString(KEY_MACHINE_NUMBER, null);
        String cashierId = prefs.getString(KEY_CASHIER_ID, null);
        if (machineNumber == null || machineNumber.trim().isEmpty()
                || cashierId == null || cashierId.trim().isEmpty()) {
            return null;
        }
        return new DeviceConfig(
                machineNumber,
                cashierId,
                nonEmpty(prefs.getString(KEY_CASHIER_NAME, null), "CASHIER #" + cashierId),
                nonEmpty(prefs.getString(KEY_CONFIGURED_AT, null), "")
        );
    }

    public void clearDeviceConfig() {
        prefs.edit()
                .remove(KEY_MACHINE_NUMBER)
                .remove(KEY_CASHIER_ID)
                .remove(KEY_CASHIER_NAME)
                .remove(KEY_CONFIGURED_AT)
                .apply();
    }

    private static String nonEmpty(String value, String fallback) {
        return (value == null || value.trim().isEmpty()) ? fallback : value;
    }
}
