package com.yuval.tashchetz.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.yuval.tashchetz.R;
import com.yuval.tashchetz.ui.ViewModelFactory;
import com.yuval.tashchetz.ui.main.MainActivity;

/**
 * Login screen with email and password (Firebase Auth).
 * MVVM: the screen only shows the state of LoginViewModel and passes taps on to it.
 */
public class LoginActivity extends AppCompatActivity {

    private LoginViewModel viewModel;

    private TextInputEditText inputEmail;
    private TextInputEditText inputPassword;
    private MaterialButton buttonLogin;
    private TextView textError;
    private View progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        inputEmail = findViewById(R.id.input_email);
        inputPassword = findViewById(R.id.input_password);
        buttonLogin = findViewById(R.id.button_login);
        textError = findViewById(R.id.text_error);
        progress = findViewById(R.id.progress);

        viewModel = new ViewModelProvider(this, new ViewModelFactory()).get(LoginViewModel.class);
        observeViewModel();

        buttonLogin.setOnClickListener(v -> viewModel.login(
                textOf(inputEmail), textOf(inputPassword)));
        findViewById(R.id.link_register).setOnClickListener(
                v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void observeViewModel() {
        viewModel.getLoading().observe(this, loading -> {
            progress.setVisibility(loading ? View.VISIBLE : View.GONE);
            // Block a second tap while the first request is still running
            buttonLogin.setEnabled(!loading);
        });

        viewModel.getErrorMessage().observe(this, messageId -> {
            if (messageId == null) {
                textError.setVisibility(View.GONE);
            } else {
                textError.setText(messageId);
                textError.setVisibility(View.VISIBLE);
            }
        });

        viewModel.getLoggedIn().observe(this, loggedIn -> {
            if (loggedIn) {
                openMainScreen();
            }
        });
    }

    /** Opens the main screen and clears the back stack, so Back does not return to login. */
    private void openMainScreen() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    /** The text in a field, or an empty string if it has none. */
    private static String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }
}
