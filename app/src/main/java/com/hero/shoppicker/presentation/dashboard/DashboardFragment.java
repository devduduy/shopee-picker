package com.hero.shoppicker.presentation.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.hero.shoppicker.HeroShopPickerApp;
import com.hero.shoppicker.databinding.FragmentDashboardBinding;
import com.hero.shoppicker.domain.model.DashboardSummary;
import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.UserSession;
import com.hero.shoppicker.presentation.main.MainNavigator;
import com.hero.shoppicker.presentation.picker.list.ShopPickerFilter;
import com.hero.shoppicker.presentation.picker.list.ShopPickerListFragment;

/**
 * Operational home control center showing operator context, terminal readiness, KPIs, and priority orders.
 */
public final class DashboardFragment extends Fragment {
    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;
    private PriorityOrderAdapter priorityAdapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        HeroShopPickerApp app = (HeroShopPickerApp) requireActivity().getApplication();
        viewModel = new ViewModelProvider(this, app.getAppContainer().getViewModelFactory())
                .get(DashboardViewModel.class);

        MainNavigator navigator = (MainNavigator) requireActivity();

        priorityAdapter = new PriorityOrderAdapter(order -> navigator.openOrderDetail(order.getId()));
        binding.rvPriorityOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPriorityOrders.setAdapter(priorityAdapter);

        binding.swipeRefresh.setOnRefreshListener(() -> {
            viewModel.loadDashboard();
            binding.swipeRefresh.setRefreshing(false);
        });

        binding.btnSetupPos.setOnClickListener(v -> navigator.openDeviceSettings());
        binding.btnBannerChangePos.setOnClickListener(v -> navigator.openDeviceSettings());
        binding.btnOpenShopPicker.setOnClickListener(v ->
                navigator.openShopPicker(ShopPickerListFragment.TAB_PENDING, ShopPickerFilter.ALL)
        );

        binding.cardKpiPending.setOnClickListener(v ->
                navigator.openShopPicker(ShopPickerListFragment.TAB_PENDING, ShopPickerFilter.PENDING)
        );
        binding.cardKpiDraft.setOnClickListener(v ->
                navigator.openShopPicker(ShopPickerListFragment.TAB_PENDING, ShopPickerFilter.DRAFT)
        );
        binding.cardKpiSuspend.setOnClickListener(v ->
                navigator.openShopPicker(ShopPickerListFragment.TAB_PENDING, ShopPickerFilter.SUSPEND_PICKING)
        );
        binding.cardKpiCompleted.setOnClickListener(v ->
                navigator.openShopPicker(ShopPickerListFragment.TAB_COMPLETED, ShopPickerFilter.ALL)
        );

        viewModel.getUiState().observe(getViewLifecycleOwner(), this::renderState);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.loadDashboard();
        }
    }

    private void renderState(DashboardViewModel.UiState state) {
        UserSession session = state.getSession();
        if (session != null) {
            binding.tvAvatarInitials.setText(session.getInitials());
            binding.tvOperatorName.setText(session.getFullName());
            binding.tvOperatorStore.setText(session.getRole() + " • " + session.getStoreDisplay());
        }

        DeviceConfig config = state.getDeviceConfig();
        if (config != null && config.isComplete()) {
            binding.layoutBannerTerminalConfigured.setVisibility(View.VISIBLE);
            binding.tvBannerTerminalText.setText(
                    "Machine: " + config.getMachineNumber() + " • Cashier: " + config.getCashierDisplay()
            );
            binding.cardPosWarning.setVisibility(View.GONE);
        } else {
            binding.layoutBannerTerminalConfigured.setVisibility(View.GONE);
            binding.cardPosWarning.setVisibility(View.VISIBLE);
        }

        DashboardSummary summary = state.getSummary();
        binding.tvKpiPendingCount.setText(String.valueOf(summary.getPendingCount()));
        binding.tvKpiDraftCount.setText(String.valueOf(summary.getDraftCount()));
        binding.tvKpiSuspendCount.setText(String.valueOf(summary.getSuspendPickingCount()));
        binding.tvKpiCompletedCount.setText(String.valueOf(summary.getCompletedCount()));

        priorityAdapter.submitList(state.getPriorityOrders());
        boolean hasOrders = state.getPriorityOrders() != null && !state.getPriorityOrders().isEmpty();
        binding.rvPriorityOrders.setVisibility(hasOrders ? View.VISIBLE : View.GONE);
        binding.tvNoPriorityOrders.setVisibility(hasOrders ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
