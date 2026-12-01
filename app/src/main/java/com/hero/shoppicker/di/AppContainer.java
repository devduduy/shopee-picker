package com.hero.shoppicker.di;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.hero.shoppicker.data.local.SessionPreferences;
import com.hero.shoppicker.data.repository.DeviceConfigRepositoryImpl;
import com.hero.shoppicker.data.repository.DummyAuthRepositoryImpl;
import com.hero.shoppicker.data.repository.DummyOrderRepositoryImpl;
import com.hero.shoppicker.domain.repository.AuthRepository;
import com.hero.shoppicker.domain.repository.DeviceConfigRepository;
import com.hero.shoppicker.domain.repository.OrderRepository;
import com.hero.shoppicker.presentation.dashboard.DashboardViewModel;
import com.hero.shoppicker.presentation.login.LoginViewModel;
import com.hero.shoppicker.presentation.picker.detail.OrderDetailViewModel;
import com.hero.shoppicker.presentation.picker.list.ShopPickerListViewModel;
import com.hero.shoppicker.presentation.profile.ProfileViewModel;
import com.hero.shoppicker.presentation.settings.DeviceSettingsViewModel;

/**
 * Lightweight manual dependency container instantiated once at application startup.
 */
public final class AppContainer {
    private final SessionPreferences sessionPreferences;
    private final AuthRepository authRepository;
    private final DeviceConfigRepository deviceConfigRepository;
    private final OrderRepository orderRepository;
    private final ViewModelProvider.Factory viewModelFactory;

    public AppContainer(Context applicationContext) {
        this.sessionPreferences = new SessionPreferences(applicationContext);
        this.authRepository = new DummyAuthRepositoryImpl(sessionPreferences);
        this.deviceConfigRepository = new DeviceConfigRepositoryImpl(sessionPreferences);
        this.orderRepository = new DummyOrderRepositoryImpl();
        this.viewModelFactory = new AppViewModelFactory(this);
    }

    public AuthRepository getAuthRepository() {
        return authRepository;
    }

    public DeviceConfigRepository getDeviceConfigRepository() {
        return deviceConfigRepository;
    }

    public OrderRepository getOrderRepository() {
        return orderRepository;
    }

    public ViewModelProvider.Factory getViewModelFactory() {
        return viewModelFactory;
    }

    private static final class AppViewModelFactory implements ViewModelProvider.Factory {
        private final AppContainer container;

        AppViewModelFactory(AppContainer container) {
            this.container = container;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(LoginViewModel.class)) {
                return (T) new LoginViewModel(container.authRepository);
            }
            if (modelClass.isAssignableFrom(DashboardViewModel.class)) {
                return (T) new DashboardViewModel(
                        container.authRepository,
                        container.deviceConfigRepository,
                        container.orderRepository
                );
            }
            if (modelClass.isAssignableFrom(ShopPickerListViewModel.class)) {
                return (T) new ShopPickerListViewModel(
                        container.deviceConfigRepository,
                        container.orderRepository
                );
            }
            if (modelClass.isAssignableFrom(OrderDetailViewModel.class)) {
                return (T) new OrderDetailViewModel(
                        container.deviceConfigRepository,
                        container.orderRepository
                );
            }
            if (modelClass.isAssignableFrom(DeviceSettingsViewModel.class)) {
                return (T) new DeviceSettingsViewModel(
                        container.authRepository,
                        container.deviceConfigRepository
                );
            }
            if (modelClass.isAssignableFrom(ProfileViewModel.class)) {
                return (T) new ProfileViewModel(
                        container.authRepository,
                        container.deviceConfigRepository
                );
            }
            throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
        }
    }
}
