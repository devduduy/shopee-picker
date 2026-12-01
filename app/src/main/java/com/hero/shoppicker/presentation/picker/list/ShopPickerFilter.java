package com.hero.shoppicker.presentation.picker.list;

import com.hero.shoppicker.domain.model.HhtPickingStatus;

/**
 * Status filter options displayed on the Pending tab of Shop Picker.
 */
public enum ShopPickerFilter {
    ALL,
    PENDING,
    DRAFT,
    SUSPEND_PICKING;

    public boolean matches(HhtPickingStatus status) {
        if (this == ALL) {
            return status != HhtPickingStatus.COMPLETED;
        }
        if (this == PENDING) {
            return status == HhtPickingStatus.PENDING;
        }
        if (this == DRAFT) {
            return status == HhtPickingStatus.DRAFT;
        }
        return status == HhtPickingStatus.SUSPEND_PICKING;
    }
}
