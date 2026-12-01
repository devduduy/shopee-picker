package com.hero.shoppicker.presentation.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.hero.shoppicker.HeroShopPickerApp;
import com.hero.shoppicker.R;
import com.hero.shoppicker.databinding.FragmentProfileBinding;
import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.UserSession;
import com.hero.shoppicker.presentation.main.MainNavigator;

/**
 * Displays authenticated operator profile, active store & terminal info, and session logout.
 */
public final class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private ProfileViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        HeroShopPickerApp app = (HeroShopPickerApp) requireActivity().getApplication();
        viewModel = new ViewModelProvider(this, app.getAppContainer().getViewModelFactory())
                .get(ProfileViewModel.class);

        MainNavigator navigator = (MainNavigator) requireActivity();

        binding.btnLogout.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Logout")
                .setMessage("Keluar dari sesi operator saat ini? Perubahan lokal Draft & konfigurasi HHT tetap tersimpan.")
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.nav_logout, (d, w) -> navigator.logoutToLogin())
                .show());

        viewModel.getUiState().observe(getViewLifecycleOwner(), state -> {
            UserSession session = state.getSession();
            if (session != null) {
                binding.tvProfileAvatar.setText(session.getInitials());
                binding.tvProfileName.setText(session.getFullName());
                binding.tvProfileUsername.setText("Username: " + session.getUsername());
                binding.tvProfileRoleBadge.setText(session.getRole());
                binding.tvProfileStore.setText(session.getStoreDisplay());
            }

            DeviceConfig config = state.getDeviceConfig();
            if (config != null && config.isComplete()) {
                binding.tvProfileDeviceConfig.setText(
                        config.getMachineNumber() + " • " + config.getCashierDisplay()
                );
            } else {
                binding.tvProfileDeviceConfig.setText("Belum dikonfigurasi (Atur di Pengaturan HHT)");
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.loadProfile();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
