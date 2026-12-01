package com.hero.shoppicker.presentation.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.hero.shoppicker.HeroShopPickerApp;
import com.hero.shoppicker.R;
import com.hero.shoppicker.databinding.ActivityMainBinding;
import com.hero.shoppicker.di.AppContainer;
import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.domain.model.UserSession;
import com.hero.shoppicker.presentation.common.WindowInsetsHelper;
import com.hero.shoppicker.presentation.dashboard.DashboardFragment;
import com.hero.shoppicker.presentation.login.LoginActivity;
import com.hero.shoppicker.presentation.picker.detail.OrderDetailFragment;
import com.hero.shoppicker.presentation.picker.list.ShopPickerFilter;
import com.hero.shoppicker.presentation.picker.list.ShopPickerListFragment;
import com.hero.shoppicker.presentation.picker.success.OrderCompletionSuccessFragment;
import com.hero.shoppicker.presentation.profile.ProfileFragment;
import com.hero.shoppicker.presentation.settings.DeviceSettingsFragment;

/**
 * Single-Activity host managing the 58dp Hero Navy Toolbar, 286dp Navigation Drawer, and Fragment workflow.
 */
public final class MainActivity extends AppCompatActivity implements MainNavigator {
    private ActivityMainBinding binding;
    private AppContainer appContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        appContainer = ((HeroShopPickerApp) getApplication()).getAppContainer();

        if (appContainer.getAuthRepository().getCurrentSession() == null) {
            navigateToLogin();
            return;
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.configureLightContentOnNavyStatusBar(getWindow());
        WindowInsetsHelper.applyTopInsetPadding(binding.toolbarContainer);
        WindowInsetsHelper.applyBottomSystemBarAndImePadding(binding.fragmentContainer);
        WindowInsetsHelper.applyTopInsetPadding(binding.navigationView.getHeaderView(0));

        setupToolbarAndDrawer();
        setupBackHandling();
        refreshDrawerHeader();

        if (savedInstanceState == null) {
            showTopLevelFragment(new DashboardFragment(), R.id.nav_dashboard, getString(R.string.dashboard_title));
        } else {
            syncChromeWithTopFragment();
        }
    }

    private void setupToolbarAndDrawer() {
        binding.btnToolbarNav.setOnClickListener(v -> {
            if (isAtTopLevel()) {
                refreshDrawerHeader();
                binding.drawerLayout.openDrawer(GravityCompat.START);
            } else {
                getSupportFragmentManager().popBackStack();
            }
        });

        binding.navigationView.setNavigationItemSelectedListener(item -> {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                openDashboard();
                return true;
            } else if (id == R.id.nav_shop_picker) {
                openShopPicker(ShopPickerListFragment.TAB_PENDING, ShopPickerFilter.ALL);
                return true;
            } else if (id == R.id.nav_settings) {
                openDeviceSettings();
                return true;
            } else if (id == R.id.nav_profile) {
                openProfile();
                return true;
            } else if (id == R.id.nav_logout) {
                confirmLogout();
                return false;
            }
            return false;
        });

        getSupportFragmentManager().addOnBackStackChangedListener(this::syncChromeWithTopFragment);
    }

    private void setupBackHandling() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START);
                    return;
                }
                if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    getSupportFragmentManager().popBackStack();
                    return;
                }
                Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
                if (!(current instanceof DashboardFragment)) {
                    openDashboard();
                } else {
                    finish();
                }
            }
        });
    }

    @Override
    public void openDashboard() {
        showTopLevelFragment(new DashboardFragment(), R.id.nav_dashboard, getString(R.string.dashboard_title));
    }

    @Override
    public void openShopPicker(int initialTab, ShopPickerFilter initialFilter) {
        ShopPickerListFragment fragment = ShopPickerListFragment.newInstance(initialTab, initialFilter);
        showTopLevelFragment(fragment, R.id.nav_shop_picker, getString(R.string.picker_title));
    }

    @Override
    public void openOrderDetail(String orderId) {
        OrderDetailFragment fragment = OrderDetailFragment.newInstance(orderId);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack("order_detail")
                .commit();
    }

    @Override
    public void openOrderCompletionSuccess(Order completedOrder) {
        OrderCompletionSuccessFragment fragment = OrderCompletionSuccessFragment.newInstance(completedOrder);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack("order_success")
                .commit();
    }

    @Override
    public void openDeviceSettings() {
        showTopLevelFragment(new DeviceSettingsFragment(), R.id.nav_settings, getString(R.string.settings_title));
    }

    @Override
    public void openProfile() {
        showTopLevelFragment(new ProfileFragment(), R.id.nav_profile, getString(R.string.profile_title));
    }

    @Override
    public void refreshDrawerHeader() {
        View header = binding.navigationView.getHeaderView(0);
        if (header == null) {
            return;
        }
        TextView tvStore = header.findViewById(R.id.tvDrawerStore);
        TextView tvDevice = header.findViewById(R.id.tvDrawerDevice);

        UserSession session = appContainer.getAuthRepository().getCurrentSession();
        if (session != null) {
            tvStore.setText(session.getStoreDisplay());
        }
        DeviceConfig config = appContainer.getDeviceConfigRepository().getDeviceConfig();
        if (config != null && config.isComplete()) {
            tvDevice.setText("HHT: " + config.getMachineNumber() + " • Kasir: " + config.getCashierDisplay());
        } else {
            tvDevice.setText("HHT: Belum dikonfigurasi");
        }
    }

    @Override
    public void updateToolbarTitle(String title) {
        if (binding != null && title != null) {
            binding.tvToolbarTitle.setText(title);
        }
    }

    @Override
    public void logoutToLogin() {
        appContainer.getAuthRepository().logout();
        navigateToLogin();
    }

    private void showTopLevelFragment(Fragment fragment, int menuItemId, String title) {
        getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
        binding.navigationView.setCheckedItem(menuItemId);
        binding.tvToolbarTitle.setText(title);
        updateChromeMode(true);
    }

    private void syncChromeWithTopFragment() {
        boolean topLevel = isAtTopLevel();
        updateChromeMode(topLevel);

        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        if (current instanceof DashboardFragment) {
            binding.navigationView.setCheckedItem(R.id.nav_dashboard);
            binding.tvToolbarTitle.setText(R.string.dashboard_title);
        } else if (current instanceof ShopPickerListFragment) {
            binding.navigationView.setCheckedItem(R.id.nav_shop_picker);
            binding.tvToolbarTitle.setText(R.string.picker_title);
        } else if (current instanceof DeviceSettingsFragment) {
            binding.navigationView.setCheckedItem(R.id.nav_settings);
            binding.tvToolbarTitle.setText(R.string.settings_title);
        } else if (current instanceof ProfileFragment) {
            binding.navigationView.setCheckedItem(R.id.nav_profile);
            binding.tvToolbarTitle.setText(R.string.profile_title);
        } else if (current instanceof OrderCompletionSuccessFragment) {
            binding.tvToolbarTitle.setText(R.string.success_headline);
        }
    }

    private void updateChromeMode(boolean isTopLevel) {
        if (isTopLevel) {
            binding.btnToolbarNav.setImageResource(R.drawable.ic_menu);
            binding.btnToolbarNav.setContentDescription(getString(R.string.cd_open_drawer));
            binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
        } else {
            binding.btnToolbarNav.setImageResource(R.drawable.ic_arrow_back);
            binding.btnToolbarNav.setContentDescription(getString(R.string.cd_navigate_back));
            binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
        }
    }

    private boolean isAtTopLevel() {
        return getSupportFragmentManager().getBackStackEntryCount() == 0;
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Konfirmasi Logout")
                .setMessage("Keluar dari sesi operator saat ini? Perubahan lokal Draft & konfigurasi HHT tetap tersimpan aman.")
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.nav_logout, (d, w) -> logoutToLogin())
                .show();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
