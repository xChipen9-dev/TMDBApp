package com.example.tmdbapp.data.settings;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

public class SettingsRepositorio {

    public static final String DEFAULT_LANG = "es-ES";

    private static final String PREFS = "tmdb_settings";

    private static final String KEY_NAME = "user_name";
    private static final String KEY_LANG = "language";
    private static final String KEY_WIFI = "wifi_only_images";
    private static final String KEY_DARK = "dark_mode";

    private final SharedPreferences prefs;

    public SettingsRepositorio(@NonNull Context ctx) {
        prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public String getUserName() {
        return prefs.getString(KEY_NAME, "");
    }

    public String getLanguage() {
        return prefs.getString(KEY_LANG, "es-ES");
    }

    public boolean isWifiImagesOnly() {
        return prefs.getBoolean(KEY_WIFI, false);
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK, false);
    }

    public void save(String name, String lang, boolean wifiOnly, boolean dark) {
        prefs.edit()
                .putString(KEY_NAME, name)
                .putString(KEY_LANG, lang)
                .putBoolean(KEY_WIFI, wifiOnly)
                .putBoolean(KEY_DARK, dark)
                .apply();
    }

    public void reset() {
        prefs.edit()
                .clear()
                .apply();
    }
}
