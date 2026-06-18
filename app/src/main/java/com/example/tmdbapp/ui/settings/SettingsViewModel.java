package com.example.tmdbapp.ui.settings;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.tmdbapp.data.repositorio.UsersRepositorio;
import com.example.tmdbapp.data.settings.SettingsRepositorio;

public class SettingsViewModel extends AndroidViewModel {

    private final SettingsRepositorio prefsRepo;
    private final UsersRepositorio userRepo;

    public SettingsViewModel(@NonNull Application app) {
        super(app);
        prefsRepo = new SettingsRepositorio(app);
        userRepo = new UsersRepositorio();
    }

    public LiveData<String> observeName() {
        return userRepo.observeDisplayName();
    }

    public LiveData<String> observePhotoUrl() {
        return userRepo.observePhotoUrl();
    }

    public LiveData<String> observeAvatar() {
        return userRepo.observeAvatar();
    }

    public boolean getWifiOnly() {
        return prefsRepo.isWifiImagesOnly();
    }

    public boolean getDark() {
        return prefsRepo.isDarkMode();
    }

    public String getLang() {
        return prefsRepo.getLanguage();
    }

    public void savePrefs(String lang, boolean wifiOnly, boolean dark) {
        prefsRepo.save("", lang, wifiOnly, dark);
    }

    public void saveDisplayName(String name, Runnable onOk, java.util.function.Consumer<String> onError) {
        userRepo.saveDisplayName(name)
                .addOnSuccessListener(v -> {
                    if (onOk != null) onOk.run();
                })
                .addOnFailureListener(e -> {
                    if (onError != null) onError.accept(e.getMessage());
                });
    }

    public void savePhotoUrl(String photoUrl, Runnable onOk, java.util.function.Consumer<String> onError) {
        userRepo.savePhotoUrl(photoUrl)
                .addOnSuccessListener(v -> {
                    if (onOk != null) onOk.run();
                })
                .addOnFailureListener(e -> {
                    if (onError != null) onError.accept(e.getMessage());
                });
    }

    public void clearPhotoAndSetDefaultAvatar(Runnable onOk, java.util.function.Consumer<String> onError) {
        userRepo.clearPhotoAndSetDefaultAvatar()
                .addOnSuccessListener(v -> {
                    if (onOk != null) onOk.run();
                })
                .addOnFailureListener(e -> {
                    if (onError != null) onError.accept(e.getMessage());
                });
    }

    public void resetPrefs() {
        prefsRepo.reset();
    }
}