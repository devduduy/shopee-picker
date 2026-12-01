package com.hero.shoppicker.domain.model;

/**
 * Explicit outcome wrapper replacing silent nulls or unchecked exceptions across domain and repository boundaries.
 */
public final class Result<T> {
    private final boolean success;
    private final T data;
    private final String errorMessage;

    private Result(boolean success, T data, String errorMessage) {
        this.success = success;
        this.data = data;
        this.errorMessage = errorMessage;
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(true, data, null);
    }

    public static <T> Result<T> error(String errorMessage) {
        String safeMessage = (errorMessage == null || errorMessage.trim().isEmpty())
                ? "Terjadi kesalahan yang tidak diketahui."
                : errorMessage.trim();
        return new Result<>(false, null, safeMessage);
    }

    public boolean isSuccess() {
        return success;
    }

    public T getData() {
        return data;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
