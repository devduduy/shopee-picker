package com.hero.shoppicker.presentation.picker.list;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.hero.shoppicker.HeroShopPickerApp;
import com.hero.shoppicker.R;
import com.hero.shoppicker.databinding.DialogQuickScanBinding;
import com.hero.shoppicker.databinding.FragmentShopPickerListBinding;
import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.domain.model.Result;
import com.hero.shoppicker.presentation.common.ScannerKeyHelper;
import com.hero.shoppicker.presentation.main.MainNavigator;

/**
 * Operational Shop Picker list supporting Pending/Completed tabs, status chips, debounced search, and wedge scan.
 */
public final class ShopPickerListFragment extends Fragment {
    public static final int TAB_PENDING = 0;
    public static final int TAB_COMPLETED = 1;

    private static final String ARG_TAB = "arg_tab";
    private static final String ARG_FILTER = "arg_filter";
    private static final long SEARCH_DEBOUNCE_MS = 250L;

    private FragmentShopPickerListBinding binding;
    private ShopPickerListViewModel viewModel;
    private OrderListAdapter adapter;

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingSearchRunnable;
    private boolean suppressTabCallback = false;
    private boolean suppressChipCallback = false;

    public static ShopPickerListFragment newInstance(int initialTab, ShopPickerFilter initialFilter) {
        ShopPickerListFragment fragment = new ShopPickerListFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_TAB, initialTab);
        args.putString(ARG_FILTER, initialFilter != null ? initialFilter.name() : ShopPickerFilter.ALL.name());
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
        binding = FragmentShopPickerListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        HeroShopPickerApp app = (HeroShopPickerApp) requireActivity().getApplication();
        viewModel = new ViewModelProvider(this, app.getAppContainer().getViewModelFactory())
                .get(ShopPickerListViewModel.class);

        MainNavigator navigator = (MainNavigator) requireActivity();

        adapter = new OrderListAdapter(order -> navigator.openOrderDetail(order.getId()));
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOrders.setAdapter(adapter);

        setupTabsAndChips();
        setupSearchAndScan(navigator);
        setupActions(navigator);
        observeState(navigator);

        if (savedInstanceState == null) {
            Bundle args = getArguments();
            int initialTab = args != null ? args.getInt(ARG_TAB, TAB_PENDING) : TAB_PENDING;
            String filterName = args != null ? args.getString(ARG_FILTER, ShopPickerFilter.ALL.name()) : ShopPickerFilter.ALL.name();
            ShopPickerFilter initialFilter = ShopPickerFilter.valueOf(filterName);
            viewModel.initializePreset(initialTab, initialFilter);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.refreshOrders();
        }
    }

    private void setupTabsAndChips() {
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (!suppressTabCallback) {
                    viewModel.setActiveTab(tab.getPosition());
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        binding.chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (suppressChipCallback || checkedIds.isEmpty()) {
                return;
            }
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chipPending) {
                viewModel.setFilter(ShopPickerFilter.PENDING);
            } else if (checkedId == R.id.chipDraft) {
                viewModel.setFilter(ShopPickerFilter.DRAFT);
            } else if (checkedId == R.id.chipSuspend) {
                viewModel.setFilter(ShopPickerFilter.SUSPEND_PICKING);
            } else {
                viewModel.setFilter(ShopPickerFilter.ALL);
            }
        });
    }

    private void setupSearchAndScan(MainNavigator navigator) {
        binding.etSearchOrder.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (pendingSearchRunnable != null) {
                    searchHandler.removeCallbacks(pendingSearchRunnable);
                }
                String query = s != null ? s.toString() : "";
                pendingSearchRunnable = () -> viewModel.setSearchQuery(query);
                searchHandler.postDelayed(pendingSearchRunnable, SEARCH_DEBOUNCE_MS);
            }
        });

        ScannerKeyHelper.attachScanSubmitListener(binding.etSearchOrder, () -> {
            if (pendingSearchRunnable != null) {
                searchHandler.removeCallbacks(pendingSearchRunnable);
            }
            String query = binding.etSearchOrder.getText() != null
                    ? binding.etSearchOrder.getText().toString()
                    : "";
            viewModel.handleScanOrSearchSubmit(query);
        });

        binding.btnResetFilter.setOnClickListener(v -> {
            if (pendingSearchRunnable != null) {
                searchHandler.removeCallbacks(pendingSearchRunnable);
            }
            binding.etSearchOrder.setText("");
            viewModel.resetFilters();
        });

        binding.fabQuickScan.setOnClickListener(v -> showQuickScanDialog(navigator));
    }

    private void setupActions(MainNavigator navigator) {
        binding.layoutPosStrip.setOnClickListener(v -> navigator.openDeviceSettings());
        binding.swipeRefresh.setOnRefreshListener(() -> {
            viewModel.refreshOrders();
            binding.swipeRefresh.setRefreshing(false);
        });
    }

    private void observeState(MainNavigator navigator) {
        viewModel.getUiState().observe(getViewLifecycleOwner(), state -> {
            renderPosStrip(state.getDeviceConfig());

            suppressTabCallback = true;
            TabLayout.Tab pendingTab = binding.tabLayout.getTabAt(TAB_PENDING);
            TabLayout.Tab completedTab = binding.tabLayout.getTabAt(TAB_COMPLETED);
            if (pendingTab != null) {
                pendingTab.setText(getString(R.string.tab_pending, state.getPendingTabCount()));
            }
            if (completedTab != null) {
                completedTab.setText(getString(R.string.tab_completed, state.getCompletedTabCount()));
            }
            TabLayout.Tab targetTab = binding.tabLayout.getTabAt(state.getActiveTab());
            if (targetTab != null && !targetTab.isSelected()) {
                targetTab.select();
            }
            suppressTabCallback = false;

            boolean isPendingTab = state.getActiveTab() == TAB_PENDING;
            binding.scrollStatusChips.setVisibility(isPendingTab ? View.VISIBLE : View.GONE);

            suppressChipCallback = true;
            int chipId = R.id.chipAll;
            if (state.getActiveFilter() == ShopPickerFilter.PENDING) {
                chipId = R.id.chipPending;
            } else if (state.getActiveFilter() == ShopPickerFilter.DRAFT) {
                chipId = R.id.chipDraft;
            } else if (state.getActiveFilter() == ShopPickerFilter.SUSPEND_PICKING) {
                chipId = R.id.chipSuspend;
            }
            binding.chipGroupStatus.check(chipId);
            suppressChipCallback = false;

            int count = state.getOrders().size();
            binding.tvListHeader.setText(isPendingTab
                    ? "On Going Shopee Orders (" + count + ")"
                    : "Completed Orders (" + count + ")");

            adapter.submitList(state.getOrders());
            boolean empty = state.getOrders().isEmpty();
            binding.rvOrders.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.layoutEmptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        viewModel.getOpenOrderEvent().observe(getViewLifecycleOwner(), event -> {
            Order matched = event.getContentIfNotHandled();
            if (matched != null) {
                navigator.openOrderDetail(matched.getId());
            }
        });

        viewModel.getFeedbackEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event.getContentIfNotHandled();
            if (message != null && binding != null) {
                Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private void renderPosStrip(@Nullable DeviceConfig config) {
        if (config != null && config.isComplete()) {
            binding.layoutPosStrip.setBackgroundResource(R.drawable.bg_stat_box);
            binding.tvPosStripText.setText(
                    "Machine: " + config.getMachineNumber() + " • Cashier: " + config.getCashierDisplay()
            );
            binding.tvPosStripText.setTextColor(ContextCompat.getColor(requireContext(), R.color.hero_navy));
            binding.tvPosStripAction.setText(R.string.dashboard_change_pos);
            binding.tvPosStripAction.setTextColor(ContextCompat.getColor(requireContext(), R.color.hero_blue));
        } else {
            binding.layoutPosStrip.setBackgroundResource(R.drawable.bg_chip_amber);
            binding.tvPosStripText.setText("Terminal HHT belum diatur — wajib sebelum Create Order");
            binding.tvPosStripText.setTextColor(ContextCompat.getColor(requireContext(), R.color.hero_amber));
            binding.tvPosStripAction.setText("Atur");
            binding.tvPosStripAction.setTextColor(ContextCompat.getColor(requireContext(), R.color.hero_red));
        }
    }

    private void showQuickScanDialog(MainNavigator navigator) {
        DialogQuickScanBinding dialogBinding = DialogQuickScanBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogBinding.getRoot())
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton("Cari Order", null)
                .create();

        dialog.setOnShowListener(d -> {
            dialogBinding.etQuickScanOrderNo.requestFocus();
            Runnable submit = () -> {
                String code = dialogBinding.etQuickScanOrderNo.getText() != null
                        ? dialogBinding.etQuickScanOrderNo.getText().toString()
                        : "";
                Result<Order> result = viewModel.findOrderByExactNumber(code);
                if (result.isSuccess()) {
                    dialog.dismiss();
                    navigator.openOrderDetail(result.getData().getId());
                } else {
                    dialogBinding.tilQuickScanOrderNo.setError(result.getErrorMessage());
                    dialogBinding.etQuickScanOrderNo.selectAll();
                }
            };
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> submit.run());
            ScannerKeyHelper.attachScanSubmitListener(dialogBinding.etQuickScanOrderNo, submit);
        });

        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (pendingSearchRunnable != null) {
            searchHandler.removeCallbacks(pendingSearchRunnable);
        }
        binding = null;
    }
}
