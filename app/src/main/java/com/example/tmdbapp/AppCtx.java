package com.example.tmdbapp;

import android.app.Application;

public class AppCtx extends Application {

    private static AppCtx instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    public static AppCtx get() {
        return instance;
    }
}
