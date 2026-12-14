package com.yuval.tashchetz.data;

import androidx.annotation.Nullable;

import com.yuval.tashchetz.data.remote.AuthDataSource;

/**
 * The ViewModels' only access point to login, registration and logout (MVVM).
 * For now it only passes the calls on to AuthDataSource. Later, when there is Firestore,
 * registration will also create the user's document here (nextIndex, streak, points),
 * and the ViewModels will not change.
 */
public class AuthRepository {

    private final AuthDataSource authDataSource;

    public AuthRepository(AuthDataSource authDataSource) {
        this.authDataSource = authDataSource;
    }

    public boolean isLoggedIn() {
        return authDataSource.isLoggedIn();
    }

    @Nullable
    public String getDisplayName() {
        return authDataSource.getDisplayName();
    }

    public void login(String email, String password, RepositoryCallback<Void> callback) {
        authDataSource.login(email, password, callback);
    }

    public void register(String name, String email, String password, RepositoryCallback<Void> callback) {
        authDataSource.register(name, email, password, callback);
    }

    public void logout() {
        authDataSource.logout();
    }
}
