package com.restaurant.foodorder;

import android.app.Application;
import cat.ereza.customactivityoncrash.config.CaocConfig;

public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        CaocConfig.Builder.create()
                .showErrorDetails(true)
                .showRestartButton(true)
                .trackActivities(true)
                .apply();
    }
}