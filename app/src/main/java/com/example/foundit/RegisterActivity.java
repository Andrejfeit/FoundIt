package com.example.foundit;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.db.UserRepository;
import com.example.foundit.utils.InsetsHelper;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Registration form. Saves the new user in the "users" table and returns to the login screen.
 */
public class RegisterActivity extends AppCompatActivity {

    private static final String USERNAME_PATTERN = "[A-Za-z0-9_]{3,20}";

    private TextInputLayout usernameLayout;
    private TextInputLayout phoneLayout;
    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout confirmLayout;
    private TextInputEditText usernameInput;
    private TextInputEditText phoneInput;
    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;
    private TextInputEditText confirmInput;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.register_root), true);

        userRepository = new UserRepository(this);

        usernameLayout = findViewById(R.id.register_username_layout);
        phoneLayout = findViewById(R.id.register_phone_layout);
        emailLayout = findViewById(R.id.register_email_layout);
        passwordLayout = findViewById(R.id.register_password_layout);
        confirmLayout = findViewById(R.id.register_confirm_layout);
        usernameInput = findViewById(R.id.register_username);
        phoneInput = findViewById(R.id.register_phone);
        emailInput = findViewById(R.id.register_email);
        passwordInput = findViewById(R.id.register_password);
        confirmInput = findViewById(R.id.register_confirm);

        Button registerButton = findViewById(R.id.btn_register);
        Button loginButton = findViewById(R.id.btn_go_login);

        registerButton.setOnClickListener(v -> attemptRegister());
        loginButton.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        usernameLayout.setError(null);
        phoneLayout.setError(null);
        emailLayout.setError(null);
        passwordLayout.setError(null);
        confirmLayout.setError(null);

        String username = textOf(usernameInput);
        String phone = textOf(phoneInput);
        String email = textOf(emailInput);
        String password = rawTextOf(passwordInput);
        String confirm = rawTextOf(confirmInput);

        if (TextUtils.isEmpty(username)) {
            showError(usernameLayout, R.string.error_username_required);
        } else if (!username.matches(USERNAME_PATTERN)) {
            showError(usernameLayout, R.string.error_username_invalid);
        } else if (userRepository.usernameExists(username)) {
            showError(usernameLayout, R.string.error_username_taken);
        } else if (TextUtils.isEmpty(phone) && TextUtils.isEmpty(email)) {
            // At least one way to be contacted is required.
            showError(phoneLayout, R.string.error_contact_required);
        } else if (!TextUtils.isEmpty(phone) && !Patterns.PHONE.matcher(phone).matches()) {
            showError(phoneLayout, R.string.error_phone_invalid);
        } else if (!TextUtils.isEmpty(email) && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(emailLayout, R.string.error_email_invalid);
        } else if (TextUtils.isEmpty(password)) {
            showError(passwordLayout, R.string.error_password_required);
        } else if (password.length() < LoginActivity.MIN_PASSWORD_LENGTH) {
            showError(passwordLayout, R.string.error_password_short);
        } else if (!password.equals(confirm)) {
            showError(confirmLayout, R.string.error_passwords_mismatch);
        } else if (!userRepository.register(username, password, phone, email)) {
            Toast.makeText(this, R.string.error_register_failed, Toast.LENGTH_SHORT).show();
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
        return rawTextOf(input).trim();
    }

    private static String rawTextOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }
}
