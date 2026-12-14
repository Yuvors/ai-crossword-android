package com.yuval.tashchetz.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.yuval.tashchetz.R;
import com.yuval.tashchetz.data.AuthRepository;
import com.yuval.tashchetz.data.RepositoryCallback;

/**
 * State and decisions of the login screen.
 * Checks the fields before sending them, and tells the screen what to show through LiveData.
 */
public class LoginViewModel extends ViewModel {

    private final AuthRepository authRepository;

    /** True while waiting for Firebase: the screen shows a progress indicator and blocks the button. */
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);

    /** A string resource with the error to show, or null when there is no error. */
    private final MutableLiveData<Integer> errorMessage = new MutableLiveData<>();

    /** Becomes true once the login succeeds: the screen moves to the main screen. */
    private final MutableLiveData<Boolean> loggedIn = new MutableLiveData<>(false);

    public LoginViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<Integer> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getLoggedIn() {
        return loggedIn;
    }

    /** Called when the user taps "login". */
    public void login(String email, String password) {
        email = email.trim();
        if (email.isEmpty() || password.isEmpty()) {
            errorMessage.setValue(R.string.error_empty_fields);
            return;
        }

        errorMessage.setValue(null);
        loading.setValue(true);
        authRepository.login(email, password, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                loading.setValue(false);
                loggedIn.setValue(true);
            }

            @Override
            public void onFailure(int messageId) {
                loading.setValue(false);
                errorMessage.setValue(messageId);
            }
        });
    }
}
