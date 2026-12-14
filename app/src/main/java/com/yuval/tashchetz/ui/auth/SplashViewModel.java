package com.yuval.tashchetz.ui.auth;

import androidx.lifecycle.ViewModel;

import com.yuval.tashchetz.data.AuthRepository;

/**
 * The opening screen only needs to know where to go next: to the main screen or to login.
 */
public class SplashViewModel extends ViewModel {

    private final AuthRepository authRepository;

    public SplashViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public boolean isLoggedIn() {
        return authRepository.isLoggedIn();
    }
}
