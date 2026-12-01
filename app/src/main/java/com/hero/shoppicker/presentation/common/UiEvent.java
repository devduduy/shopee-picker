package com.hero.shoppicker.presentation.common;

/**
 * Single-consumption event wrapper preventing duplicate navigation or snackbar triggers across lifecycle changes.
 */
public final class UiEvent<T> {
    private final T content;
    private boolean handled = false;

    public UiEvent(T content) {
        this.content = content;
    }

    public T getContentIfNotHandled() {
        if (handled) {
            return null;
        }
        handled = true;
        return content;
    }
}
