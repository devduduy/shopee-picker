package com.hero.shoppicker.presentation.picker.detail;

import com.hero.shoppicker.data.repository.DummyOrderRepositoryImpl;
import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.HhtPickingStatus;
import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.domain.model.Result;
import com.hero.shoppicker.domain.repository.DeviceConfigRepository;
import com.hero.shoppicker.testutil.InstantTaskExecutorRule;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public final class OrderDetailViewModelTest {

    @Rule
    public final InstantTaskExecutorRule instantRule = new InstantTaskExecutorRule();

    private DummyOrderRepositoryImpl orderRepository;
    private InMemoryDeviceConfigRepo deviceConfigRepository;
    private OrderDetailViewModel viewModel;

    @Before
    public void setUp() {
        orderRepository = new DummyOrderRepositoryImpl();
        deviceConfigRepository = new InMemoryDeviceConfigRepo();
        viewModel = new OrderDetailViewModel(deviceConfigRepository, orderRepository);
    }

    @Test
    public void createOrder_withoutDeviceConfig_emitsMissingDeviceConfigEvent() {
        Order pending = orderRepository.findOrderByNumber("2608101UFFD2D7").getData();
        viewModel.loadOrder(pending.getId(), false);

        viewModel.createOrder();

        assertNotNull(viewModel.getMissingDeviceConfigEvent().getValue().getContentIfNotHandled());
        assertEquals(HhtPickingStatus.PENDING, viewModel.getOrder().getValue().getPickingSession().getHhtStatus());
    }

    @Test
    public void scanProductCode_incrementsPartialDraftQtyAndStopsAtOrderedQty() {
        Order draft = orderRepository.findOrderByNumber("260716T0S40GEQ").getData();
        viewModel.loadOrder(draft.getId(), false);

        // Item 1 (SKU 3052850) starts at 1/2
        viewModel.scanProductCode("3052850");
        assertTrue(viewModel.getScanFeedback().getValue().isSuccess());
        assertEquals(new BigDecimal("2"), viewModel.getCurrentQtyForItem(draft.getItems().get(0)));

        // Second scan at 2/2 warns without over-picking
        viewModel.scanProductCode("8992753052850");
        assertEquals(new BigDecimal("2"), viewModel.getCurrentQtyForItem(draft.getItems().get(0)));
    }

    @Test
    public void requestSaveReady_withPartialQty_triggersPokaYokeConfirmationEvent() {
        Order draft = orderRepository.findOrderByNumber("260716T0S40GEQ").getData();
        viewModel.loadOrder(draft.getId(), false);

        viewModel.requestSaveReady();
        List<String> partial = viewModel.getConfirmPartialSaveEvent().getValue().getContentIfNotHandled();
        assertNotNull(partial);
        assertEquals(1, partial.size());
    }

    private static final class InMemoryDeviceConfigRepo implements DeviceConfigRepository {
        private DeviceConfig config;

        @Override
        public DeviceConfig getDeviceConfig() {
            return config;
        }

        @Override
        public Result<DeviceConfig> saveDeviceConfig(String machineNumber, String cashierId, String cashierPassword) {
            config = new DeviceConfig(machineNumber, cashierId, "IVAN", "2026-08-10T18:00:00+07:00");
            return Result.success(config);
        }

        @Override
        public String resolveCashierName(String cashierId) {
            return "IVAN";
        }

        @Override
        public void clearDeviceConfig() {
            config = null;
        }
    }
}
