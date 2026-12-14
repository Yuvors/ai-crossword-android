package com.yuval.tashchetz.data.remote;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.yuval.tashchetz.R;
import com.yuval.tashchetz.data.RepositoryCallback;

/**
 * The only class that talks to Firebase Authentication.
 * Turns Firebase's results and exceptions into a RepositoryCallback with a Hebrew message,
 * so no other class in the app needs to know Firebase.
 */
public class AuthDataSource {

    private final FirebaseAuth auth;

    public AuthDataSource() {
        // FirebaseAuth is a singleton: every call returns the same object
        auth = FirebaseAuth.getInstance();
    }

    /** Checks whether a user is logged in. Firebase remembers the login between app launches. */
    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    /** Returns the display name of the logged-in user, or null if there is none. */
    @Nullable
    public String getDisplayName() {
        FirebaseUser user = auth.getCurrentUser();
        return user == null ? null : user.getDisplayName();
    }

    /** Logs in with email and password. */
    public void login(String email, String password, RepositoryCallback<Void> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(toLoginMessage(e)));
    }

    /**
     * Creates a new user, and then saves the display name in the user's Firebase profile.
     * Two requests one after the other: the name can only be set once the user exists.
     */
    public void register(String name, String email, String password, RepositoryCallback<Void> callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    UserProfileChangeRequest profile = new UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build();
                    result.getUser().updateProfile(profile)
                            // The account already exists, so even if saving the name fails we continue
                            .addOnCompleteListener(task -> callback.onSuccess(null));
                })
                .addOnFailureListener(e -> callback.onFailure(toRegisterMessage(e)));
    }

    /** Logs out. Takes effect immediately, without a request to the server. */
    public void logout() {
        auth.signOut();
    }

    /** Chooses a message for a failed login. */
    @StringRes
    private int toLoginMessage(Exception e) {
        // Firebase does not tell whether the email or the password is wrong (it protects
        // the list of registered emails), so both cases get the same message
        if (e instanceof FirebaseAuthInvalidUserException
                || e instanceof FirebaseAuthInvalidCredentialsException) {
            return R.string.error_wrong_credentials;
        }
        return toCommonMessage(e);
    }

    /** Chooses a message for a failed registration. The order matters: a weak password is also invalid credentials. */
    @StringRes
    private int toRegisterMessage(Exception e) {
        if (e instanceof FirebaseAuthUserCollisionException) {
            return R.string.error_email_in_use;
        }
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return R.string.error_weak_password;
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return R.string.error_invalid_email;
        }
        return toCommonMessage(e);
    }

    /** Errors that can happen in any request. */
    @StringRes
    private int toCommonMessage(Exception e) {
        if (e instanceof FirebaseNetworkException) {
            return R.string.error_no_network;
        }
        if (e instanceof FirebaseTooManyRequestsException) {
            return R.string.error_too_many_attempts;
        }
        return R.string.error_unknown;
    }
}
