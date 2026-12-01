package com.hero.shoppicker.data.repository;

import com.hero.shoppicker.data.local.SessionPreferences;
import com.hero.shoppicker.domain.model.Result;
import com.hero.shoppicker.domain.model.UserSession;
import com.hero.shoppicker.domain.repository.AuthRepository;
import com.hero.shoppicker.domain.validator.DeviceConfigValidator;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Local Phase 1 authentication repository backing login and session persistence.
 */
public final class DummyAuthRepositoryImpl implements AuthRepository {
    private static final Map<String, String> STORE_DIRECTORY = new HashMap<>();

    static {
        STORE_DIRECTORY.put("0112", "Hero Kota Wisata");
        STORE_DIRECTORY.put("0105", "Hero Pondok Indah");
        STORE_DIRECTORY.put("0118", "Hero Kemang Villa");
        STORE_DIRECTORY.put("0124", "Hero Taman Anggrek");
    }

    private final SessionPreferences preferences;

    public DummyAuthRepositoryImpl(SessionPreferences preferences) {
        this.preferences = preferences;
    }

    @Override
    public Result<UserSession> login(String storeCode, String username, String password) {
        Result<Void> validation = DeviceConfigValidator.validateLoginCredentials(storeCode, username, password);
        if (!validation.isSuccess()) {
            return Result.error(validation.getErrorMessage());
        }

        String normalizedStore = storeCode.trim();
        String normalizedUser = username.trim();
        String storeName = STORE_DIRECTORY.getOrDefault(normalizedStore, "Hero Store " + normalizedStore);
        String fullName = resolveDisplayName(normalizedUser);
        String role = normalizedUser.toLowerCase(Locale.ROOT).contains("spv")
                ? "Store Supervisor"
                : "Online Store Admin";
        String nowIso = OffsetDateTime.now(ZoneOffset.ofHours(7)).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        UserSession session = new UserSession(
                "usr-" + normalizedStore + "-" + normalizedUser.toLowerCase(Locale.ROOT),
                normalizedUser,
                fullName,
                role,
                "11111111-1111-1111-1111-00000000" + normalizedStore,
                normalizedStore,
                storeName,
                nowIso
        );
        preferences.saveUserSession(session);
        return Result.success(session);
    }

    @Override
    public UserSession getCurrentSession() {
        return preferences.getUserSession();
    }

    @Override
    public void logout() {
        preferences.clearUserSession();
    }

    private static String resolveDisplayName(String username) {
        String lower = username.toLowerCase(Locale.ROOT);
        if (lower.startsWith("admin")) {
            return "Rina Kusuma";
        }
        if (lower.startsWith("spv")) {
            return "Budi Santoso";
        }
        if (lower.equals("ivan") || lower.contains("168")) {
            return "Ivan Pratama";
        }
        String[] parts = username.replace('.', ' ').replace('_', ' ').trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(part.substring(0, 1).toUpperCase(Locale.ROOT));
            if (part.length() > 1) {
                sb.append(part.substring(1).toLowerCase(Locale.ROOT));
            }
        }
        return sb.length() > 0 ? sb.toString() : username;
    }
}
