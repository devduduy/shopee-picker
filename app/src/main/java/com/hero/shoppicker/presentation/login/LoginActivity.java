package com.hero.shoppicker.presentation.login;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.hero.shoppicker.BuildConfig;
import com.hero.shoppicker.HeroShopPickerApp;
import com.hero.shoppicker.R;
import com.hero.shoppicker.databinding.ActivityLoginBinding;
import com.hero.shoppicker.domain.model.UserSession;
import com.hero.shoppicker.presentation.common.ScannerKeyHelper;
import com.hero.shoppicker.presentation.common.WindowInsetsHelper;
import com.hero.shoppicker.presentation.main.MainActivity;

/**
 * Store authentication gate before entering operational Hero Shop Picker screens.
 */
public final class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private LoginViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        HeroShopPickerApp app = (HeroShopPickerApp) getApplication();
        viewModel = new ViewModelProvider(this, app.getAppContainer().getViewModelFactory())
                .get(LoginViewModel.class);

        if (viewModel.hasActiveSession()) {
            navigateToMain();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.configureLightContentOnNavyStatusBar(getWindow());
        WindowInsetsHelper.applyStatusBarScrimAndBottomInsets(binding.statusBarScrim, binding.scrollLogin);

        binding.tvVersion.setText(getString(R.string.version_format, BuildConfig.VERSION_NAME));

        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        ScannerKeyHelper.attachScanSubmitListener(binding.etPassword, this::attemptLogin);

        observeState();
    }

    private void observeState() {
        viewModel.getErrorMessage().observe(this, error -> {
            if (error == null || error.isEmpty()) {
                binding.tvLoginError.setVisibility(View.GONE);
            } else {
                binding.tvLoginError.setText(error);
                binding.tvLoginError.setVisibility(View.VISIBLE);
            }
        });

        viewModel.getLoginSuccessEvent().observe(this, event -> {
            UserSession session = event.getContentIfNotHandled();
            if (session != null) {
                navigateToMain();
            }
        });
    }

    private void attemptLogin() {
        String storeCode = textOf(binding.etStoreCode.getText());
        String username = textOf(binding.etUsername.getText());
        String password = textOf(binding.etPassword.getText());
        viewModel.login(storeCode, username, password);
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private static String textOf(CharSequence seq) {
        return seq == null ? "" : seq.toString();
    }
}
