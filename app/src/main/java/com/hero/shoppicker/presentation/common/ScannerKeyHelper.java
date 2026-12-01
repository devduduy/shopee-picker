package com.hero.shoppicker.presentation.common;

import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;

/**
 * Unifies soft-IME Done/Search events and hardware laser wedge scanner Enter key events without double-firing.
 */
public final class ScannerKeyHelper {

    private ScannerKeyHelper() {
    }

    public static void attachScanSubmitListener(EditText editText, Runnable onSubmit) {
        editText.setOnEditorActionListener((v, actionId, event) -> {
            boolean isImeSubmit = actionId == EditorInfo.IME_ACTION_DONE
                    || actionId == EditorInfo.IME_ACTION_SEARCH
                    || actionId == EditorInfo.IME_ACTION_GO;
            if (isImeSubmit) {
                onSubmit.run();
                return true;
            }
            if (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER) {
                if (event.getAction() == KeyEvent.ACTION_UP) {
                    onSubmit.run();
                }
                return true;
            }
            return false;
        });

        editText.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_ENTER && event != null) {
                if (event.getAction() == KeyEvent.ACTION_UP) {
                    onSubmit.run();
                }
                return true;
            }
            return false;
        });
    }
}
