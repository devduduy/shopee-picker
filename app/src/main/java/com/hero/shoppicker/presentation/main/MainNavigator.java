package com.hero.shoppicker.presentation.main;

import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.presentation.picker.list.ShopPickerFilter;

/**
 * Navigation contract implemented by MainActivity so child fragments stay decoupled from activity internals.
 */
public interface MainNavigator {
    void openDashboard();

    void openShopPicker(int initialTab, ShopPickerFilter initialFilter);

    void openOrderDetail(String orderId);

    void openOrderCompletionSuccess(Order completedOrder);

    void openDeviceSettings();

    void openProfile();

    void refreshDrawerHeader();

    void updateToolbarTitle(String title);

    void logoutToLogin();
}
