package com.hero.shoppicker.domain.model;

import java.util.Locale;
import java.util.Objects;

/**
 * Authenticated Hero store personnel session.
 */
public final class UserSession {
    private final String userId;
    private final String username;
    private final String fullName;
    private final String role;
    private final String storeId;
    private final String storeCode;
    private final String storeName;
    private final String loggedInAtIso;

    public UserSession(
            String userId,
            String username,
            String fullName,
            String role,
            String storeId,
            String storeCode,
            String storeName,
            String loggedInAtIso
    ) {
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.username = Objects.requireNonNull(username, "username must not be null");
        this.fullName = Objects.requireNonNull(fullName, "fullName must not be null");
        this.role = Objects.requireNonNull(role, "role must not be null");
        this.storeId = Objects.requireNonNull(storeId, "storeId must not be null");
        this.storeCode = Objects.requireNonNull(storeCode, "storeCode must not be null");
        this.storeName = Objects.requireNonNull(storeName, "storeName must not be null");
        this.loggedInAtIso = Objects.requireNonNull(loggedInAtIso, "loggedInAtIso must not be null");
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getRole() {
        return role;
    }

    public String getStoreId() {
        return storeId;
    }

    public String getStoreCode() {
        return storeCode;
    }

    public String getStoreName() {
        return storeName;
    }

    public String getLoggedInAtIso() {
        return loggedInAtIso;
    }

    public String getStoreDisplay() {
        return storeCode + " - " + storeName;
    }

    public String getInitials() {
        String trimmed = fullName.trim();
        if (trimmed.isEmpty()) {
            return "HR";
        }
        String[] parts = trimmed.split("\\s+");
        if (parts.length == 1) {
            String single = parts[0].toUpperCase(Locale.ROOT);
            return single.length() >= 2 ? single.substring(0, 2) : single;
        }
        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase(Locale.ROOT);
    }
}
