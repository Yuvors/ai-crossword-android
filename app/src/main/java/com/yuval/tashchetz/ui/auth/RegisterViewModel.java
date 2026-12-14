package com.yuval.tashchetz.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.yuval.tashchetz.R;
import com.yuval.tashchetz.data.AuthRepository;
import com.yuval.tashchetz.data.RepositoryCallback;

/**
 * State and decisions of the registration screen.
 * Checks the fields before sending them, and tells the screen what to show through LiveData.
 */
public class RegisterViewModel extends ViewModel {

    /** The shortest password Firebase accepts. */
    public static final int MIN_PASSWORD_LENGTH = 6;

    private final AuthRepository authRepository;

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> registered = new MutableLiveData<>(false);

    public RegisterViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<Integer> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getRegistered() {
        return registered;
    }

    /** Called when the user taps "register". */
    public void register(String name, String email, String password, String passwordConfirm) {
        name = name.trim();
        email = email.trim();

        Integer error = validate(name, email, password, passwordConfirm);
        if (error != null) {
            errorMessage.setValue(error);
            return;
        }

        errorMessage.setValue(null);
        loading.setValue(true);
        authRepository.register(name, email, password, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                loading.setValue(false);
                registered.setValue(true);
            }

            @Override
            public void onFailure(int messageId) {
                loading.setValue(false);
                errorMessage.setValue(messageId);
            }
        });
    }

    /**
     * Checks the fields in order and returns the first error, or null if they are all valid.
     * Checking here saves a request to Firebase that would fail anyway.
     */
    private Integer validate(String name, String email, String password, String passwordConfirm) {
        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || passwordConfirm.isEmpty()) {
            return R.string.error_empty_fields;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            return R.string.error_weak_password;
        }
        if (!password.equals(passwordConfirm)) {
            return R.string.error_passwords_differ;
        }
        return null;
    }
}
