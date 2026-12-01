package com.hero.shoppicker;

import android.app.Application;

import com.hero.shoppicker.di.AppContainer;

/**
 * Application entry point holding the singleton manual dependency container.
 */
public final class HeroShopPickerApp extends Application {
    private AppContainer appContainer;

    @Override
    public void onCreate() {
        super.onCreate();
        appContainer = new AppContainer(this);
    }

    public AppContainer getAppContainer() {
        return appContainer;
    }
}
