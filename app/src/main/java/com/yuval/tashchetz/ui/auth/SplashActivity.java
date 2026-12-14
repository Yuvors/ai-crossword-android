package com.yuval.tashchetz.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.yuval.tashchetz.R;
import com.yuval.tashchetz.ui.ViewModelFactory;
import com.yuval.tashchetz.ui.main.MainActivity;

/**
 * Opening screen. Shows the logo for a moment, then moves to the main screen
 * if the user is already logged in (Firebase remembers it), or to login if not.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        SplashViewModel viewModel =
                new ViewModelProvider(this, new ViewModelFactory()).get(SplashViewModel.class);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Class<?> next = viewModel.isLoggedIn() ? MainActivity.class : LoginActivity.class;
            startActivity(new Intent(this, next));
            finish();
        }, SPLASH_DELAY_MS);
    }
}
