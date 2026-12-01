package com.hero.shoppicker.presentation.profile;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.UserSession;
import com.hero.shoppicker.domain.repository.AuthRepository;
import com.hero.shoppicker.domain.repository.DeviceConfigRepository;

/**
 * Exposes logged-in store user and active HHT device metadata for Profile screen.
 */
public final class ProfileViewModel extends ViewModel {
    private final AuthRepository authRepository;
    private final DeviceConfigRepository deviceConfigRepository;
    private final MutableLiveData<UiState> uiState = new MutableLiveData<>();

    public ProfileViewModel(
            AuthRepository authRepository,
            DeviceConfigRepository deviceConfigRepository
    ) {
        this.authRepository = authRepository;
        this.deviceConfigRepository = deviceConfigRepository;
    }

    public LiveData<UiState> getUiState() {
        return uiState;
    }

    public void loadProfile() {
        uiState.setValue(new UiState(
                authRepository.getCurrentSession(),
                deviceConfigRepository.getDeviceConfig()
        ));
    }

    public static final class UiState {
        private final UserSession session;
        private final DeviceConfig deviceConfig;

        public UiState(UserSession session, DeviceConfig deviceConfig) {
            this.session = session;
            this.deviceConfig = deviceConfig;
        }

        public UserSession getSession() {
            return session;
        }

        public DeviceConfig getDeviceConfig() {
            return deviceConfig;
        }
    }
}
