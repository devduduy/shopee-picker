package com.hero.shoppicker.presentation.picker.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.hero.shoppicker.HeroShopPickerApp;
import com.hero.shoppicker.R;
import com.hero.shoppicker.databinding.FragmentOrderDetailBinding;
import com.hero.shoppicker.domain.model.HhtPickingSession;
import com.hero.shoppicker.domain.model.HhtPickingStatus;
import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.domain.model.OrderRefund;
import com.hero.shoppicker.domain.model.OrderReturn;
import com.hero.shoppicker.domain.validator.OrderActionValidator;
import com.hero.shoppicker.presentation.common.CurrencyFormatter;
import com.hero.shoppicker.presentation.common.DateTimeFormatterUtil;
import com.hero.shoppicker.presentation.common.ScannerKeyHelper;
import com.hero.shoppicker.presentation.common.StatusBadgeBinder;
import com.hero.shoppicker.presentation.main.MainNavigator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Operational picking & verification screen adapting dynamically across PENDING, DRAFT, SUSPEND_PICKING, and COMPLETED.
 */
public final class OrderDetailFragment extends Fragment {
    private static final String ARG_ORDER_ID = "arg_order_id";

    private FragmentOrderDetailBinding binding;
    private OrderDetailViewModel viewModel;
    private OrderItemAdapter itemAdapter;
    private String orderId;

    public static OrderDetailFragment newInstance(String orderId) {
        OrderDetailFragment fragment = new OrderDetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_ORDER_ID, orderId);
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
        binding = FragmentOrderDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        orderId = getArguments() != null ? getArguments().getString(ARG_ORDER_ID, "") : "";
        HeroShopPickerApp app = (HeroShopPickerApp) requireActivity().getApplication();
        viewModel = new ViewModelProvider(this, app.getAppContainer().getViewModelFactory())
                .get(OrderDetailViewModel.class);

        MainNavigator navigator = (MainNavigator) requireActivity();

        itemAdapter = new OrderItemAdapter((itemId, newQty) -> viewModel.updateItemQuantity(itemId, newQty));
        binding.rvOrderItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOrderItems.setAdapter(itemAdapter);

        setupInteractions(navigator);
        observeState(navigator);

        viewModel.loadOrder(orderId, false);
    }

    private void setupInteractions(MainNavigator navigator) {
        binding.swipeRefresh.setOnRefreshListener(() -> {
            viewModel.loadOrder(orderId, true);
            binding.swipeRefresh.setRefreshing(false);
        });

        Runnable submitScan = () -> {
            String code = binding.etScanProduct.getText() != null
                    ? binding.etScanProduct.getText().toString()
                    : "";
            viewModel.scanProductCode(code);
        };
        binding.btnScanPlusOne.setOnClickListener(v -> submitScan.run());
        ScannerKeyHelper.attachScanSubmitListener(binding.etScanProduct, submitScan);

        binding.btnCreateOrder.setOnClickListener(v -> viewModel.createOrder());
        binding.btnPendingDelete.setOnClickListener(v -> viewModel.requestDeleteOrder());

        binding.btnSaveAsDraft.setOnClickListener(v -> {
            clearItemInputFocus();
            viewModel.saveAsDraft();
        });
        binding.btnSaveReady.setOnClickListener(v -> {
            clearItemInputFocus();
            viewModel.requestSaveReady();
        });
        binding.btnDraftDelete.setOnClickListener(v -> viewModel.requestDeleteOrder());

        binding.btnRevertToDraft.setOnClickListener(v -> showRevertConfirmDialog());
        binding.btnSuspendDelete.setOnClickListener(v -> viewModel.requestDeleteOrder());
        binding.btnCompleteOrder.setOnClickListener(v -> {
            Order current = viewModel.getOrder().getValue();
            if (current != null) {
                CompleteOrderDialogFragment.newInstance(current.getOrderNumber())
                        .show(getChildFragmentManager(), "complete_order_dialog");
            }
        });
    }

    private void observeState(MainNavigator navigator) {
        viewModel.getOrder().observe(getViewLifecycleOwner(), order -> {
            if (order == null) {
                return;
            }
            navigator.updateToolbarTitle(order.getOrderNumber());
            renderOrder(order);
        });

        viewModel.getDraftQuantities().observe(getViewLifecycleOwner(), map -> {
            Order current = viewModel.getOrder().getValue();
            if (current == null) {
                return;
            }
            itemAdapter.updateState(current.getPickingSession().getHhtStatus(), map);
            updateSummaryQtyDisplay(current, map);
        });

        viewModel.getScanFeedback().observe(getViewLifecycleOwner(), feedback -> {
            if (feedback == null) {
                return;
            }
            binding.tvScanFeedback.setVisibility(View.VISIBLE);
            binding.tvScanFeedback.setText(feedback.getMessage());
            binding.tvScanFeedback.setTextColor(ContextCompat.getColor(
                    requireContext(),
                    feedback.isSuccess() ? R.color.hero_green : R.color.hero_red
            ));
            if (feedback.isSuccess()) {
                binding.etScanProduct.setText("");
            } else {
                binding.etScanProduct.selectAll();
            }
            binding.etScanProduct.postDelayed(() -> {
                if (binding != null && binding.cardScanProduct.getVisibility() == View.VISIBLE) {
                    binding.etScanProduct.requestFocus();
                }
            }, 100L);
        });

        viewModel.getMissingDeviceConfigEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event.getContentIfNotHandled();
            if (message != null) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Terminal HHT Belum Diatur")
                        .setMessage(message)
                        .setNegativeButton(R.string.action_cancel, null)
                        .setPositiveButton("Buka Pengaturan HHT", (d, w) -> navigator.openDeviceSettings())
                        .show();
            }
        });

        viewModel.getConfirmPartialSaveEvent().observe(getViewLifecycleOwner(), event -> {
            List<String> partialItems = event.getContentIfNotHandled();
            if (partialItems != null) {
                showPartialQtyConfirmDialog(partialItems);
            }
        });

        viewModel.getDeleteBlockedEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event.getContentIfNotHandled();
            if (message != null) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Order Tidak Dapat Dihapus")
                        .setIcon(R.drawable.ic_warning)
                        .setMessage(message)
                        .setPositiveButton("Mengerti", null)
                        .show();
            }
        });

        viewModel.getConfirmDeleteEvent().observe(getViewLifecycleOwner(), event -> {
            Order orderToDelete = event.getContentIfNotHandled();
            if (orderToDelete != null) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Konfirmasi Hapus Order")
                        .setMessage("Order " + orderToDelete.getOrderNumber()
                                + " berstatus Cancelled di Shopee. Hapus order ini dari daftar HHT?")
                        .setNegativeButton(R.string.action_cancel, null)
                        .setPositiveButton(R.string.action_delete, (d, w) -> viewModel.confirmDeleteOrder())
                        .show();
            }
        });

        viewModel.getOrderCompletedEvent().observe(getViewLifecycleOwner(), event -> {
            Order completed = event.getContentIfNotHandled();
            if (completed != null) {
                navigator.openOrderCompletionSuccess(completed);
            }
        });

        viewModel.getOrderDeletedEvent().observe(getViewLifecycleOwner(), event -> {
            String deletedOrderNo = event.getContentIfNotHandled();
            if (deletedOrderNo != null) {
                Snackbar.make(binding.getRoot(), "Order " + deletedOrderNo + " telah dihapus.", Snackbar.LENGTH_SHORT).show();
                getParentFragmentManager().popBackStack();
            }
        });

        viewModel.getSnackbarEvent().observe(getViewLifecycleOwner(), event -> {
            String msg = event.getContentIfNotHandled();
            if (msg != null && binding != null) {
                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private void renderOrder(Order order) {
        HhtPickingSession session = order.getPickingSession();
        HhtPickingStatus hhtStatus = session.getHhtStatus();

        binding.tvOrderNumber.setText(order.getOrderNumber());
        StatusBadgeBinder.bindHhtStatus(
                binding.tvHhtStatusBadge,
                binding.cardOrderSummary,
                hhtStatus,
                order.isShopeeCancelled()
        );
        StatusBadgeBinder.bindShopeeStatus(binding.tvShopeeStatusBadge, order.getOrderStatus());

        binding.tvPaymentBadge.setText(order.getPaymentStatus().getLabel().toUpperCase(java.util.Locale.ROOT));
        boolean isPaid = order.getPaymentStatus().name().equals("PAID");
        binding.tvPaymentBadge.setBackgroundResource(isPaid ? R.drawable.bg_chip_green : R.drawable.bg_chip_neutral);
        binding.tvPaymentBadge.setTextColor(ContextCompat.getColor(
                requireContext(),
                isPaid ? R.color.hero_green : R.color.hero_neutral
        ));

        String courier = session.getCourierService() != null ? session.getCourierService() : "Shopee Instant";
        String buyer = session.getBuyerName() != null ? session.getBuyerName() : "-";
        binding.tvCourierAndBuyer.setText(courier + " • Pembeli: " + buyer);
        binding.tvOrderedAt.setText("Waktu Order: " + DateTimeFormatterUtil.formatDisplay(order.getOrderedAtIso()));

        if (session.hasAssignedTerminal()) {
            binding.tvAssignedTerminal.setText(
                    "Machine: " + session.getMachineNumber() + " • Cashier: " + session.getCashierDisplay()
            );
            binding.tvAssignedTerminal.setTextColor(ContextCompat.getColor(requireContext(), R.color.hero_blue));
        } else {
            binding.tvAssignedTerminal.setText("Terminal HHT: Belum diklaim (Klik Create Order)");
            binding.tvAssignedTerminal.setTextColor(ContextCompat.getColor(requireContext(), R.color.hero_text_muted));
        }

        binding.tvSummaryTotalAmount.setText(CurrencyFormatter.formatRupiah(order.getTotalAmount()));
        binding.tvItemsSectionTitle.setText("Daftar Produk (" + order.getTotalItemLines() + " Item)");

        updateSummaryQtyDisplay(order, viewModel.getDraftQuantities().getValue());

        itemAdapter.submitList(order.getItems(), () ->
                itemAdapter.updateState(hhtStatus, viewModel.getDraftQuantities().getValue())
        );

        // Mode-specific visibility
        boolean isDraft = hhtStatus == HhtPickingStatus.DRAFT;
        binding.cardScanProduct.setVisibility(isDraft ? View.VISIBLE : View.GONE);
        if (isDraft) {
            binding.etScanProduct.postDelayed(() -> {
                if (binding != null && binding.cardScanProduct.getVisibility() == View.VISIBLE) {
                    binding.etScanProduct.requestFocus();
                }
            }, 180L);
        } else {
            binding.tvScanFeedback.setVisibility(View.GONE);
        }

        boolean isCompleted = hhtStatus == HhtPickingStatus.COMPLETED;
        binding.cardCompletionSummary.setVisibility(isCompleted ? View.VISIBLE : View.GONE);
        if (isCompleted) {
            String inv = session.getInvoiceNo() != null ? session.getInvoiceNo() : "-";
            String card = session.getCardNo() != null ? session.getCardNo() : order.getOrderNumber();
            binding.tvCompletionInvoiceCard.setText("Invoice No: " + inv + "  •  Card No: " + card);
            binding.tvCompletionTerminalTime.setText(
                    "Terminal: " + session.getMachineNumber()
                            + " • Kasir: " + session.getCashierDisplay()
                            + "\nWaktu Selesai: " + DateTimeFormatterUtil.formatDisplay(order.getCompletedAtIso())
            );
        }

        if (isCompleted && order.hasReturnsOrRefunds()) {
            binding.cardReturnRefundSummary.setVisibility(View.VISIBLE);
            StringBuilder sb = new StringBuilder();
            for (OrderReturn ret : order.getReturns()) {
                sb.append("Retur ").append(ret.getReturnNumber())
                        .append(": ").append(ret.getReasonDescription());
            }
            for (OrderRefund ref : order.getRefunds()) {
                if (sb.length() > 0) {
                    sb.append("\n");
                }
                sb.append("Refund ").append(ref.getRefundNumber())
                        .append(" • ").append(CurrencyFormatter.formatRupiah(ref.getAmount()))
                        .append(" (").append(ref.getRefundMethod()).append(")");
            }
            binding.tvReturnRefundDetails.setText(sb.toString());
        } else {
            binding.cardReturnRefundSummary.setVisibility(View.GONE);
        }

        // Sticky Bottom Action Panel
        binding.layoutBottomPanel.setVisibility(isCompleted ? View.GONE : View.VISIBLE);
        binding.layoutActionsPending.setVisibility(hhtStatus == HhtPickingStatus.PENDING ? View.VISIBLE : View.GONE);
        binding.layoutActionsDraft.setVisibility(hhtStatus == HhtPickingStatus.DRAFT ? View.VISIBLE : View.GONE);
        binding.layoutActionsSuspend.setVisibility(hhtStatus == HhtPickingStatus.SUSPEND_PICKING ? View.VISIBLE : View.GONE);
    }

    private void updateSummaryQtyDisplay(Order order, @Nullable Map<String, BigDecimal> draftMap) {
        HhtPickingStatus status = order.getPickingSession().getHhtStatus();
        String orderedStr = OrderActionValidator.formatQty(order.getTotalOrderedQty());
        if (status == HhtPickingStatus.PENDING) {
            binding.tvSummaryItemQty.setText(order.getTotalItemLines() + " Item • Ordered " + orderedStr);
        } else if (status == HhtPickingStatus.DRAFT && draftMap != null) {
            BigDecimal picked = viewModel.getDraftTotalPickedQty();
            binding.tvSummaryItemQty.setText(
                    order.getTotalItemLines() + " Item • Picked "
                            + OrderActionValidator.formatQty(picked) + "/" + orderedStr
            );
        } else {
            binding.tvSummaryItemQty.setText(
                    order.getTotalItemLines() + " Item • Picked "
                            + OrderActionValidator.formatQty(order.getTotalShippedQty()) + "/" + orderedStr
            );
        }
    }

    private void showPartialQtyConfirmDialog(List<String> partialItems) {
        StringBuilder details = new StringBuilder();
        details.append("Sebagian item memiliki Shipped Qty lebih kecil dari Ordered Qty:\n\n");
        for (String line : partialItems) {
            details.append("• ").append(line).append("\n");
        }
        details.append("\nTetap tandai pesanan ini sebagai Suspend Picking (Siap Driver)?");

        new AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Partial Picking")
                .setMessage(details.toString())
                .setNegativeButton("Periksa Kembali", null)
                .setPositiveButton("Tetap Save (Ready)", (d, w) -> viewModel.confirmSaveReady())
                .show();
    }

    private void showRevertConfirmDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Revert to Draft")
                .setMessage("Pesanan akan dikembalikan ke status Draft agar Shipped Qty dapat diedit kembali. Pesanan belum siap diserahkan ke driver sampai di-Save ulang.")
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_revert_draft, (d, w) -> viewModel.revertToDraft())
                .show();
    }

    private void clearItemInputFocus() {
        View currentFocus = requireActivity().getCurrentFocus();
        if (currentFocus != null) {
            currentFocus.clearFocus();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
