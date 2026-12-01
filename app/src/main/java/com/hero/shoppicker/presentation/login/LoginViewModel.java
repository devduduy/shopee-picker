package com.hero.shoppicker.presentation.login;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.hero.shoppicker.domain.model.Result;
import com.hero.shoppicker.domain.model.UserSession;
import com.hero.shoppicker.domain.repository.AuthRepository;
import com.hero.shoppicker.presentation.common.UiEvent;

/**
 * Handles store personnel authentication and initial session routing.
 */
public final class LoginViewModel extends ViewModel {
    private final AuthRepository authRepository;
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<UiEvent<UserSession>> loginSuccessEvent = new MutableLiveData<>();

    public LoginViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<UiEvent<UserSession>> getLoginSuccessEvent() {
        return loginSuccessEvent;
    }

    public boolean hasActiveSession() {
        return authRepository.getCurrentSession() != null;
    }

    public void login(String storeCode, String username, String password) {
        errorMessage.setValue(null);
        Result<UserSession> result = authRepository.login(storeCode, username, password);
        if (result.isSuccess()) {
            loginSuccessEvent.setValue(new UiEvent<>(result.getData()));
        } else {
            errorMessage.setValue(result.getErrorMessage());
        }
    }
}
