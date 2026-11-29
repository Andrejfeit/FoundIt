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
    private TextInputLayout contactLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout confirmLayout;
    private TextInputEditText usernameInput;
    private TextInputEditText contactInput;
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
        contactLayout = findViewById(R.id.register_contact_layout);
        passwordLayout = findViewById(R.id.register_password_layout);
        confirmLayout = findViewById(R.id.register_confirm_layout);
        usernameInput = findViewById(R.id.register_username);
        contactInput = findViewById(R.id.register_contact);
        passwordInput = findViewById(R.id.register_password);
        confirmInput = findViewById(R.id.register_confirm);

        Button registerButton = findViewById(R.id.btn_register);
        Button loginButton = findViewById(R.id.btn_go_login);

        registerButton.setOnClickListener(v -> attemptRegister());
        loginButton.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        usernameLayout.setError(null);
        contactLayout.setError(null);
        passwordLayout.setError(null);
        confirmLayout.setError(null);

        String username = textOf(usernameInput);
        String contact = textOf(contactInput);
        String password = rawTextOf(passwordInput);
        String confirm = rawTextOf(confirmInput);

        if (TextUtils.isEmpty(username)) {
            showError(usernameLayout, R.string.error_username_required);
        } else if (!username.matches(USERNAME_PATTERN)) {
            showError(usernameLayout, R.string.error_username_invalid);
        } else if (userRepository.usernameExists(username)) {
            showError(usernameLayout, R.string.error_username_taken);
        } else if (TextUtils.isEmpty(contact)) {
            showError(contactLayout, R.string.error_contact_required);
        } else if (!Patterns.EMAIL_ADDRESS.matcher(contact).matches()
                && !Patterns.PHONE.matcher(contact).matches()) {
            showError(contactLayout, R.string.error_contact_invalid);
        } else if (TextUtils.isEmpty(password)) {
            showError(passwordLayout, R.string.error_password_required);
        } else if (password.length() < LoginActivity.MIN_PASSWORD_LENGTH) {
            showError(passwordLayout, R.string.error_password_short);
        } else if (!password.equals(confirm)) {
            showError(confirmLayout, R.string.error_passwords_mismatch);
        } else if (!userRepository.register(username, password, contact)) {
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
