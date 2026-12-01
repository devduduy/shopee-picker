package com.hero.shoppicker.presentation.settings;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.snackbar.Snackbar;
import com.hero.shoppicker.HeroShopPickerApp;
import com.hero.shoppicker.R;
import com.hero.shoppicker.databinding.FragmentDeviceSettingsBinding;
import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.presentation.common.ScannerKeyHelper;
import com.hero.shoppicker.presentation.main.MainNavigator;

/**
 * Configures active HHT Machine Number (xxxxHHTyy) and Cashier credentials per shift.
 */
public final class DeviceSettingsFragment extends Fragment {
    private FragmentDeviceSettingsBinding binding;
    private DeviceSettingsViewModel viewModel;
    private String currentStorePrefix = "0112";

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentDeviceSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        HeroShopPickerApp app = (HeroShopPickerApp) requireActivity().getApplication();
        viewModel = new ViewModelProvider(this, app.getAppContainer().getViewModelFactory())
                .get(DeviceSettingsViewModel.class);

        setupListeners();
        observeState();
        viewModel.loadSettings();
    }

    private void setupListeners() {
        binding.etCashierId.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateCashierPreview(s != null ? s.toString() : "");
            }
        });

        binding.btnSaveConfig.setOnClickListener(v -> submitConfig());
        ScannerKeyHelper.attachScanSubmitListener(binding.etCashierPassword, this::submitConfig);

        binding.btnQuickFillExample.setOnClickListener(v -> {
            String sampleMachine = currentStorePrefix + "HHT01";
            binding.etMachineNumber.setText(sampleMachine);
            binding.etCashierId.setText("168");
            binding.etCashierPassword.setText("168168");
            submitConfig();
        });

        binding.btnResetConfig.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle("Reset Konfigurasi HHT")
                .setMessage("Hapus pengaturan Machine Number dan Cashier saat ini untuk pergantian shift?")
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton("Reset", (d, w) -> {
                    binding.etMachineNumber.setText("");
                    binding.etCashierId.setText("");
                    binding.etCashierPassword.setText("");
                    viewModel.resetConfig();
                    notifyDrawerChanged();
                })
                .show());
    }

    private void observeState() {
        viewModel.getStorePrefix().observe(getViewLifecycleOwner(), prefix -> {
            currentStorePrefix = prefix;
            binding.tvStorePrefixHint.setText(
                    "Prefix toko aktif: " + prefix + " (Contoh: " + prefix + "HHT01)"
            );
            binding.btnQuickFillExample.setText("Isi Contoh Cepat (" + prefix + "HHT01 / 168)");
        });

        viewModel.getCurrentConfig().observe(getViewLifecycleOwner(), this::renderCurrentConfig);
        viewModel.getMachineError().observe(getViewLifecycleOwner(), err -> binding.tilMachineNumber.setError(err));
        viewModel.getCashierIdError().observe(getViewLifecycleOwner(), err -> binding.tilCashierId.setError(err));
        viewModel.getCashierPasswordError().observe(getViewLifecycleOwner(), err ->
                binding.tilCashierPassword.setError(err)
        );

        viewModel.getMessageEvent().observe(getViewLifecycleOwner(), event -> {
            String msg = event.getContentIfNotHandled();
            if (msg != null) {
                notifyDrawerChanged();
                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private void renderCurrentConfig(@Nullable DeviceConfig config) {
        if (config != null && config.isComplete()) {
            binding.cardActiveStatus.setCardBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.hero_green_soft)
            );
            binding.cardActiveStatus.setStrokeColor(
                    ContextCompat.getColor(requireContext(), R.color.hero_green)
            );
            binding.ivActiveStatusIcon.setImageResource(R.drawable.ic_check_circle);
            binding.ivActiveStatusIcon.setColorFilter(
                    ContextCompat.getColor(requireContext(), R.color.hero_green)
            );
            binding.tvActiveStatusTitle.setText("Terminal HHT Aktif: " + config.getMachineNumber());
            binding.tvActiveStatusTitle.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.hero_green)
            );
            binding.tvActiveStatusSubtitle.setText("Kasir Bertugas: " + config.getCashierDisplay());

            if (textOf(binding.etMachineNumber.getText()).isEmpty()) {
                binding.etMachineNumber.setText(config.getMachineNumber());
            }
            if (textOf(binding.etCashierId.getText()).isEmpty()) {
                binding.etCashierId.setText(config.getCashierId());
            }
            updateCashierPreview(config.getCashierId());
            binding.btnResetConfig.setVisibility(View.VISIBLE);
        } else {
            binding.cardActiveStatus.setCardBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.hero_amber_soft)
            );
            binding.cardActiveStatus.setStrokeColor(
                    ContextCompat.getColor(requireContext(), R.color.hero_amber)
            );
            binding.ivActiveStatusIcon.setImageResource(R.drawable.ic_warning);
            binding.ivActiveStatusIcon.setColorFilter(
                    ContextCompat.getColor(requireContext(), R.color.hero_amber)
            );
            binding.tvActiveStatusTitle.setText("Belum Dikonfigurasi");
            binding.tvActiveStatusTitle.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.hero_amber)
            );
            binding.tvActiveStatusSubtitle.setText(
                    "Lengkapi Machine Number & Cashier sebelum melakukan Create Order."
            );
            binding.btnResetConfig.setVisibility(View.GONE);
        }
    }

    private void updateCashierPreview(String cashierId) {
        String preview = viewModel.previewCashierName(cashierId);
        if (preview == null) {
            binding.tvCashierPreview.setVisibility(View.GONE);
        } else {
            binding.tvCashierPreview.setText("Nama Kasir Terdeteksi: " + preview);
            binding.tvCashierPreview.setVisibility(View.VISIBLE);
        }
    }

    private void submitConfig() {
        viewModel.saveConfig(
                textOf(binding.etMachineNumber.getText()),
                textOf(binding.etCashierId.getText()),
                textOf(binding.etCashierPassword.getText())
        );
    }

    private void notifyDrawerChanged() {
        if (getActivity() instanceof MainNavigator) {
            ((MainNavigator) getActivity()).refreshDrawerHeader();
        }
    }

    private static String textOf(CharSequence seq) {
        return seq == null ? "" : seq.toString();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
