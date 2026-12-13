package com.example.foundit.models;

import androidx.annotation.Nullable;

/** A registered user's public details. At least one of phone / email is set. */
public class User {

    private final String username;
    @Nullable
    private final String phone;
    @Nullable
    private final String email;

    public User(String username, @Nullable String phone, @Nullable String email) {
        this.username = username;
        this.phone = phone;
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    @Nullable
    public String getPhone() {
        return phone;
    }

    @Nullable
    public String getEmail() {
        return email;
    }
}
