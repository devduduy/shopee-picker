package com.hero.shoppicker.presentation.picker.list;

import com.hero.shoppicker.data.repository.DummyOrderRepositoryImpl;
import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.Result;
import com.hero.shoppicker.domain.repository.DeviceConfigRepository;
import com.hero.shoppicker.testutil.InstantTaskExecutorRule;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public final class ShopPickerListViewModelTest {

    @Rule
    public final InstantTaskExecutorRule instantRule = new InstantTaskExecutorRule();

    private ShopPickerListViewModel viewModel;

    @Before
    public void setUp() {
        DummyOrderRepositoryImpl orderRepo = new DummyOrderRepositoryImpl();
        DeviceConfigRepository configRepo = new DeviceConfigRepository() {
            @Override
            public DeviceConfig getDeviceConfig() {
                return new DeviceConfig("0112HHT01", "168", "IVAN", "2026-08-10T18:00:00+07:00");
            }

            @Override
            public Result<DeviceConfig> saveDeviceConfig(String m, String c, String p) {
                return Result.error("unused");
            }

            @Override
            public String resolveCashierName(String cashierId) {
                return "IVAN";
            }

            @Override
            public void clearDeviceConfig() {
            }
        };
        viewModel = new ShopPickerListViewModel(configRepo, orderRepo);
    }

    @Test
    public void filterTabsAndChips_returnExpectedCounts() {
        viewModel.initializePreset(ShopPickerListFragment.TAB_PENDING, ShopPickerFilter.ALL);
        ShopPickerListViewModel.UiState state = viewModel.getUiState().getValue();
        assertNotNull(state);
        assertEquals(7, state.getPendingTabCount());
        assertEquals(2, state.getCompletedTabCount());
        assertEquals(7, state.getOrders().size());

        viewModel.setFilter(ShopPickerFilter.DRAFT);
        assertEquals(2, viewModel.getUiState().getValue().getOrders().size());

        viewModel.setActiveTab(ShopPickerListFragment.TAB_COMPLETED);
        assertEquals(2, viewModel.getUiState().getValue().getOrders().size());
    }

    @Test
    public void handleScanOrSearchSubmit_emitsOpenOrderEventOnExactOrderNumber() {
        viewModel.initializePreset(ShopPickerListFragment.TAB_PENDING, ShopPickerFilter.ALL);
        viewModel.handleScanOrSearchSubmit("2608101UFFD2D7");

        assertNotNull(viewModel.getOpenOrderEvent().getValue());
        assertEquals("2608101UFFD2D7",
                viewModel.getOpenOrderEvent().getValue().getContentIfNotHandled().getOrderNumber());
    }
}
