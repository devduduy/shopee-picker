package com.hero.shoppicker.presentation.picker.detail;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.hero.shoppicker.HeroShopPickerApp;
import com.hero.shoppicker.databinding.DialogCompleteOrderBinding;
import com.hero.shoppicker.domain.model.HhtPickingStatus;
import com.hero.shoppicker.presentation.common.ScannerKeyHelper;

/**
 * Handover verification modal collecting Invoice No (Kode Pengambilan) and Card No (Shopee Order No).
 */
public final class CompleteOrderDialogFragment extends DialogFragment {
    private static final String ARG_ORDER_NUMBER = "arg_order_number";

    private DialogCompleteOrderBinding binding;
    private OrderDetailViewModel detailViewModel;

    public static CompleteOrderDialogFragment newInstance(String orderNumber) {
        CompleteOrderDialogFragment fragment = new CompleteOrderDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_ORDER_NUMBER, orderNumber);
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        binding = DialogCompleteOrderBinding.inflate(getLayoutInflater());

        HeroShopPickerApp app = (HeroShopPickerApp) requireActivity().getApplication();
        detailViewModel = new ViewModelProvider(
                requireParentFragment(),
                app.getAppContainer().getViewModelFactory()
        ).get(OrderDetailViewModel.class);

        String prefillOrderNo = getArguments() != null
                ? getArguments().getString(ARG_ORDER_NUMBER, "")
                : "";
        if (savedInstanceState == null && !prefillOrderNo.isEmpty()) {
            binding.etCardNo.setText(prefillOrderNo);
        }

        binding.btnCancelComplete.setOnClickListener(v -> dismiss());
        binding.btnConfirmComplete.setOnClickListener(v -> submitComplete());
        ScannerKeyHelper.attachScanSubmitListener(binding.etCardNo, this::submitComplete);

        detailViewModel.getCompleteDialogErrorEvent().observe(this, event -> {
            String err = event.getContentIfNotHandled();
            if (err != null && binding != null) {
                binding.tvCompleteDialogError.setText(err);
                binding.tvCompleteDialogError.setVisibility(View.VISIBLE);
            }
        });

        detailViewModel.getOrder().observe(this, order -> {
            if (order != null
                    && order.getPickingSession().getHhtStatus() == HhtPickingStatus.COMPLETED
                    && getDialog() != null
                    && getDialog().isShowing()) {
                dismissAllowingStateLoss();
            }
        });

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(binding.getRoot())
                .create();

        dialog.setOnShowListener(d -> {
            binding.etInvoiceNo.requestFocus();
            if (dialog.getWindow() != null) {
                dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
            }
        });

        return dialog;
    }

    private void submitComplete() {
        binding.tvCompleteDialogError.setVisibility(View.GONE);
        String invoiceNo = binding.etInvoiceNo.getText() != null
                ? binding.etInvoiceNo.getText().toString()
                : "";
        String cardNo = binding.etCardNo.getText() != null
                ? binding.etCardNo.getText().toString()
                : "";
        detailViewModel.completeOrder(invoiceNo, cardNo);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
