package com.example.foundit;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.utils.InsetsHelper;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Registration form. Accounts are not stored yet; on success it returns to the login screen.
 */
public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout nameLayout;
    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout confirmLayout;
    private TextInputEditText nameInput;
    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;
    private TextInputEditText confirmInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.register_root), true);

        nameLayout = findViewById(R.id.register_name_layout);
        emailLayout = findViewById(R.id.register_email_layout);
        passwordLayout = findViewById(R.id.register_password_layout);
        confirmLayout = findViewById(R.id.register_confirm_layout);
        nameInput = findViewById(R.id.register_name);
        emailInput = findViewById(R.id.register_email);
        passwordInput = findViewById(R.id.register_password);
        confirmInput = findViewById(R.id.register_confirm);

        Button registerButton = findViewById(R.id.btn_register);
        Button loginButton = findViewById(R.id.btn_go_login);

        registerButton.setOnClickListener(v -> attemptRegister());
        loginButton.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        nameLayout.setError(null);
        emailLayout.setError(null);
        passwordLayout.setError(null);
        confirmLayout.setError(null);

        String name = textOf(nameInput);
        String email = textOf(emailInput);
        String password = textOf(passwordInput);
        String confirm = textOf(confirmInput);

        if (TextUtils.isEmpty(name)) {
            showError(nameLayout, R.string.error_name_required);
        } else if (TextUtils.isEmpty(email)) {
            showError(emailLayout, R.string.error_email_required);
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(emailLayout, R.string.error_email_invalid);
        } else if (TextUtils.isEmpty(password)) {
            showError(passwordLayout, R.string.error_password_required);
        } else if (password.length() < LoginActivity.MIN_PASSWORD_LENGTH) {
            showError(passwordLayout, R.string.error_password_short);
        } else if (!password.equals(confirm)) {
            showError(confirmLayout, R.string.error_passwords_mismatch);
        } else {
            Toast.makeText(this, R.string.toast_register_success, Toast.LENGTH_LONG).show();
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
