package com.example.foundit.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.example.foundit.models.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static com.example.foundit.db.DatabaseHelper.*;

/**
 * Registration and login against the "users" table. Passwords are stored as SHA-256 hashes,
 * never as plain text.
 */
public class UserRepository {

    private final DatabaseHelper dbHelper;

    public UserRepository(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    public boolean usernameExists(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_USERS, new String[]{COL_ID},
                COL_USERNAME + " = ?", new String[]{username}, null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    /**
     * Returns false if the username is already taken.
     * At least one of phone / email must be given (RegisterActivity checks this).
     */
    public boolean register(String username, String password, @Nullable String phone,
                            @Nullable String email) {
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, hashPassword(password));
        values.put(COL_PHONE, TextUtils.isEmpty(phone) ? null : phone);
        values.put(COL_EMAIL, TextUtils.isEmpty(email) ? null : email);
        values.put(COL_CONTACT, TextUtils.isEmpty(phone) ? email : phone);
        return dbHelper.getWritableDatabase().insert(TABLE_USERS, null, values) != -1;
    }

    public boolean checkLogin(String username, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_USERS, new String[]{COL_ID},
                COL_USERNAME + " = ? AND " + COL_PASSWORD + " = ?",
                new String[]{username, hashPassword(password)}, null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    /** The user's phone and email, or null if there is no such user. */
    @Nullable
    public User getUser(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_USERS, new String[]{COL_PHONE, COL_EMAIL},
                COL_USERNAME + " = ?", new String[]{username}, null, null, null)) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return new User(username, cursor.getString(0), cursor.getString(1));
        }
    }

    /** SHA-256 of the password as hex; also used for the demo user in DatabaseHelper. */
    static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
