package com.example.foundit;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.utils.InsetsHelper;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Launcher screen. There is no real authentication yet: the username must be VALID_USERNAME
 * and any password with at least MIN_PASSWORD_LENGTH characters is accepted.
 */
public class LoginActivity extends AppCompatActivity {

    public static final String VALID_USERNAME = "feit2172024";
    public static final int MIN_PASSWORD_LENGTH = 6;

    private TextInputLayout usernameLayout;
    private TextInputLayout passwordLayout;
    private TextInputEditText usernameInput;
    private TextInputEditText passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.login_root), true);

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
        String password = textOf(passwordInput);

        if (TextUtils.isEmpty(username)) {
            showError(usernameLayout, R.string.error_username_required);
        } else if (!VALID_USERNAME.equals(username)) {
            showError(usernameLayout, R.string.error_username_wrong);
        } else if (TextUtils.isEmpty(password)) {
            showError(passwordLayout, R.string.error_password_required);
        } else if (password.length() < MIN_PASSWORD_LENGTH) {
            showError(passwordLayout, R.string.error_password_short);
        } else {
            Toast.makeText(this, R.string.toast_login_success, Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }
    }

    private void showError(TextInputLayout layout, int messageRes) {
        layout.setError(getString(messageRes));
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show();
    }

    private static String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
