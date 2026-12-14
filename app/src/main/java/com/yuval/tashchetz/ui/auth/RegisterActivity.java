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
 * Registration screen: display name, email and password (Firebase Auth).
 * MVVM: the screen only shows the state of RegisterViewModel and passes taps on to it.
 */
public class RegisterActivity extends AppCompatActivity {

    private RegisterViewModel viewModel;

    private TextInputEditText inputName;
    private TextInputEditText inputEmail;
    private TextInputEditText inputPassword;
    private TextInputEditText inputPasswordConfirm;
    private MaterialButton buttonRegister;
    private TextView textError;
    private View progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        inputName = findViewById(R.id.input_name);
        inputEmail = findViewById(R.id.input_email);
        inputPassword = findViewById(R.id.input_password);
        inputPasswordConfirm = findViewById(R.id.input_password_confirm);
        buttonRegister = findViewById(R.id.button_register);
        textError = findViewById(R.id.text_error);
        progress = findViewById(R.id.progress);

        viewModel = new ViewModelProvider(this, new ViewModelFactory()).get(RegisterViewModel.class);
        observeViewModel();

        buttonRegister.setOnClickListener(v -> viewModel.register(
                textOf(inputName), textOf(inputEmail),
                textOf(inputPassword), textOf(inputPasswordConfirm)));
        // Login is the screen below this one, so going back is enough
        findViewById(R.id.link_login).setOnClickListener(v -> finish());
    }

    private void observeViewModel() {
        viewModel.getLoading().observe(this, loading -> {
            progress.setVisibility(loading ? View.VISIBLE : View.GONE);
            buttonRegister.setEnabled(!loading);
        });

        viewModel.getErrorMessage().observe(this, messageId -> {
            if (messageId == null) {
                textError.setVisibility(View.GONE);
            } else {
                textError.setText(messageId);
                textError.setVisibility(View.VISIBLE);
            }
        });

        viewModel.getRegistered().observe(this, registered -> {
            if (registered) {
                openMainScreen();
            }
        });
    }

    /** After registering the user is already logged in: open the main screen and clear the back stack. */
    private void openMainScreen() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private static String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }
}
