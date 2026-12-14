package com.yuval.tashchetz.ui.settings;

import androidx.lifecycle.ViewModel;

import com.yuval.tashchetz.data.AuthRepository;

/**
 * Decisions of the settings screen. For now only logout;
 * the game and notification settings will come with SharedPreferences.
 */
public class SettingsViewModel extends ViewModel {

    private final AuthRepository authRepository;

    public SettingsViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public void logout() {
        authRepository.logout();
    }
}
