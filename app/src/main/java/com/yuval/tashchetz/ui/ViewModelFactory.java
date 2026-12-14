package com.yuval.tashchetz.ui;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.yuval.tashchetz.data.AuthRepository;
import com.yuval.tashchetz.data.remote.AuthDataSource;
import com.yuval.tashchetz.ui.auth.LoginViewModel;
import com.yuval.tashchetz.ui.auth.RegisterViewModel;
import com.yuval.tashchetz.ui.auth.SplashViewModel;
import com.yuval.tashchetz.ui.home.HomeViewModel;
import com.yuval.tashchetz.ui.settings.SettingsViewModel;

/**
 * Creates every ViewModel in the app with the Repositories it needs.
 * ViewModelProvider cannot call a constructor with parameters by itself, so it asks this class.
 *
 * Usage in a screen:
 * new ViewModelProvider(this, new ViewModelFactory()).get(LoginViewModel.class)
 */
public class ViewModelFactory implements ViewModelProvider.Factory {

    private final AuthRepository authRepository;

    public ViewModelFactory() {
        authRepository = new AuthRepository(new AuthDataSource());
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked") // Safe: each branch creates exactly the class that was asked for
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass == SplashViewModel.class) {
            return (T) new SplashViewModel(authRepository);
        }
        if (modelClass == LoginViewModel.class) {
            return (T) new LoginViewModel(authRepository);
        }
        if (modelClass == RegisterViewModel.class) {
            return (T) new RegisterViewModel(authRepository);
        }
        if (modelClass == HomeViewModel.class) {
            return (T) new HomeViewModel(authRepository);
        }
        if (modelClass == SettingsViewModel.class) {
            return (T) new SettingsViewModel(authRepository);
        }
        throw new IllegalArgumentException("Unknown ViewModel: " + modelClass.getName());
    }
}
