package com.hero.shoppicker.presentation.picker.success;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.hero.shoppicker.databinding.FragmentOrderCompletionSuccessBinding;
import com.hero.shoppicker.domain.model.HhtPickingSession;
import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.presentation.common.CurrencyFormatter;
import com.hero.shoppicker.presentation.common.DateTimeFormatterUtil;
import com.hero.shoppicker.presentation.main.MainNavigator;
import com.hero.shoppicker.presentation.picker.list.ShopPickerFilter;
import com.hero.shoppicker.presentation.picker.list.ShopPickerListFragment;

/**
 * Confirmation screen displayed after driver handover verification moves an order to Completed (PAID).
 */
public final class OrderCompletionSuccessFragment extends Fragment {
    private static final String ARG_ORDER_NUMBER = "arg_order_number";
    private static final String ARG_INVOICE_NO = "arg_invoice_no";
    private static final String ARG_CARD_NO = "arg_card_no";
    private static final String ARG_MACHINE_NO = "arg_machine_no";
    private static final String ARG_CASHIER_DISPLAY = "arg_cashier_display";
    private static final String ARG_TOTAL_LINES = "arg_total_lines";
    private static final String ARG_TOTAL_AMOUNT = "arg_total_amount";
    private static final String ARG_COMPLETED_AT = "arg_completed_at";

    private FragmentOrderCompletionSuccessBinding binding;

    public static OrderCompletionSuccessFragment newInstance(Order completedOrder) {
        HhtPickingSession session = completedOrder.getPickingSession();
        OrderCompletionSuccessFragment fragment = new OrderCompletionSuccessFragment();
        Bundle args = new Bundle();
        args.putString(ARG_ORDER_NUMBER, completedOrder.getOrderNumber());
        args.putString(ARG_INVOICE_NO, session.getInvoiceNo());
        args.putString(ARG_CARD_NO, session.getCardNo());
        args.putString(ARG_MACHINE_NO, session.getMachineNumber());
        args.putString(ARG_CASHIER_DISPLAY, session.getCashierDisplay());
        args.putInt(ARG_TOTAL_LINES, completedOrder.getTotalItemLines());
        args.putString(ARG_TOTAL_AMOUNT, CurrencyFormatter.formatRupiah(completedOrder.getTotalAmount()));
        args.putString(ARG_COMPLETED_AT, DateTimeFormatterUtil.formatDisplay(completedOrder.getCompletedAtIso()));
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentOrderCompletionSuccessBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = getArguments();
        if (args != null) {
            binding.tvSuccessOrderNumber.setText("Shopee Order No: " + args.getString(ARG_ORDER_NUMBER, "-"));
            binding.tvSuccessInvoiceNo.setText("Invoice No (Kode Pengambilan): " + args.getString(ARG_INVOICE_NO, "-"));
            binding.tvSuccessCardNo.setText("Card No: " + args.getString(ARG_CARD_NO, "-"));
            binding.tvSuccessTerminal.setText(
                    "Machine: " + args.getString(ARG_MACHINE_NO, "-")
                            + " • Cashier: " + args.getString(ARG_CASHIER_DISPLAY, "-")
            );
            binding.tvSuccessTotals.setText(
                    "Total: " + args.getInt(ARG_TOTAL_LINES, 0) + " Item • "
                            + args.getString(ARG_TOTAL_AMOUNT, "Rp0") + " (PAID)"
            );
            binding.tvSuccessTimestamp.setText("Waktu Selesai: " + args.getString(ARG_COMPLETED_AT, "-"));
        }

        MainNavigator navigator = (MainNavigator) requireActivity();
        binding.btnBackToPicker.setOnClickListener(v ->
                navigator.openShopPicker(ShopPickerListFragment.TAB_PENDING, ShopPickerFilter.ALL)
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
