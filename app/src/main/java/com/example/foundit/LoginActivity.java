package com.example.foundit;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.db.UserRepository;
import com.example.foundit.utils.InsetsHelper;
import com.example.foundit.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Launcher screen. Checks the username/password against the "users" table. If a user is
 * already remembered in SharedPreferences, it goes straight to the main screen.
 */
public class LoginActivity extends AppCompatActivity {

    public static final int MIN_PASSWORD_LENGTH = 6;

    private TextInputLayout usernameLayout;
    private TextInputLayout passwordLayout;
    private TextInputEditText usernameInput;
    private TextInputEditText passwordInput;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (SessionManager.isLoggedIn(this)) {
            openMain();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.login_root), true);

        userRepository = new UserRepository(this);

        usernameLayout = findViewById(R.id.login_username_layout);
        passwordLayout = findViewById(R.id.login_password_layout);
        usernameInput = findViewById(R.id.login_username);
        passwordInput = findViewById(R.id.login_password);

        Button loginButton = findViewById(R.id.btn_login);
        Button registerButton = findViewById(R.id.btn_go_register);

        loginButton.setOnClickListener(v -> attemptLogin());
        registerButton.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        usernameLayout.setError(null);
        passwordLayout.setError(null);

        String username = textOf(usernameInput);
        // Passwords are not trimmed: spaces are part of the password.
        String password = passwordInput.getText() == null ? "" : passwordInput.getText().toString();

        if (TextUtils.isEmpty(username)) {
            showError(usernameLayout, R.string.error_username_required);
        } else if (TextUtils.isEmpty(password)) {
            showError(passwordLayout, R.string.error_password_required);
        } else if (!userRepository.checkLogin(username, password)) {
            showError(passwordLayout, R.string.error_login_wrong);
        } else {
            SessionManager.login(this, username);
            Toast.makeText(this, getString(R.string.toast_login_success, username),
                    Toast.LENGTH_SHORT).show();
            openMain();
        }
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void showError(TextInputLayout layout, int messageRes) {
        layout.setError(getString(messageRes));
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show();
    }

    private static String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
