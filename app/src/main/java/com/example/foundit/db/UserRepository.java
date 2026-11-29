package com.example.foundit.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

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

    /** Returns false if the username is already taken. */
    public boolean register(String username, String password, String contact) {
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, hash(password));
        values.put(COL_CONTACT, contact);
        return dbHelper.getWritableDatabase().insert(TABLE_USERS, null, values) != -1;
    }

    public boolean checkLogin(String username, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_USERS, new String[]{COL_ID},
                COL_USERNAME + " = ? AND " + COL_PASSWORD + " = ?",
                new String[]{username, hash(password)}, null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    /** The phone number or email the user registered with, or null. */
    public String getContact(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_USERS, new String[]{COL_CONTACT},
                COL_USERNAME + " = ?", new String[]{username}, null, null, null)) {
            return cursor.moveToFirst() ? cursor.getString(0) : null;
        }
    }

    private static String hash(String password) {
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
