package com.example.foundit.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Creates the SQLite database with the "items" and "users" tables and inserts the
 * sample items the first time the database is created.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "foundit.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_ITEMS = "items";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_CATEGORY = "category";
    public static final String COL_DATE = "date";
    public static final String COL_LOCATION = "location";
    public static final String COL_LATITUDE = "latitude";
    public static final String COL_LONGITUDE = "longitude";
    public static final String COL_TYPE = "type";
    public static final String COL_PHOTO = "photo";
    public static final String COL_RETURNED = "returned";
    public static final String COL_OWNER = "owner_username";

    public static final String TABLE_USERS = "users";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";
    public static final String COL_CONTACT = "contact";

    private static DatabaseHelper instance;

    /** One shared helper for the whole app, so there is only one open connection. */
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_ITEMS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_DESCRIPTION + " TEXT, "
                + COL_CATEGORY + " TEXT, "
                + COL_DATE + " TEXT, "
                + COL_LOCATION + " TEXT, "
                + COL_LATITUDE + " REAL, "
                + COL_LONGITUDE + " REAL, "
                + COL_TYPE + " TEXT NOT NULL CHECK (" + COL_TYPE + " IN ('LOST', 'FOUND')), "
                + COL_PHOTO + " TEXT, "
                + COL_RETURNED + " INTEGER NOT NULL DEFAULT 0, "
                + COL_OWNER + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT NOT NULL UNIQUE, "
                + COL_PASSWORD + " TEXT NOT NULL, "
                + COL_CONTACT + " TEXT)");

        insertSeedData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    /** The items that used to live in FakeData. Oldest first, so the newest gets the highest id. */
    private static void insertSeedData(SQLiteDatabase db) {
        seed(db, "Red scarf", "Red wool scarf, lost near the Stone Bridge.",
                "Clothing", "12.11.2026", "Old Bazaar", "LOST", 42.0000, 21.4361);
        seed(db, "Grey backpack", "Grey backpack with a laptop charger and notebooks.",
                "Bag", "14.11.2026", "Skopje City Mall", "FOUND", 42.0045, 21.3920);
        seed(db, "Student ID", "FEIT student index book.",
                "Documents", "15.11.2026", "FEIT Campus", "LOST", 42.0048, 21.4090);
        seed(db, "iPhone 13", "Blue iPhone in a transparent case, found on a bench.",
                "Electronics", "16.11.2026", "City Park", "FOUND", 42.0030, 21.4180);
        seed(db, "Car keys (VW)", "Volkswagen key with a red keychain.",
                "Keys", "17.11.2026", "Macedonia Square", "FOUND", 41.9961, 21.4316);
        seed(db, "Black leather wallet", "Black wallet with ID card and a few bank cards inside.",
                "Wallet", "18.11.2026", "Skopje City Mall", "LOST", 42.0045, 21.3920);
    }

    private static void seed(SQLiteDatabase db, String name, String description, String category,
                             String date, String location, String type,
                             double latitude, double longitude) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_CATEGORY, category);
        values.put(COL_DATE, date);
        values.put(COL_LOCATION, location);
        values.put(COL_LATITUDE, latitude);
        values.put(COL_LONGITUDE, longitude);
        values.put(COL_TYPE, type);
        values.put(COL_RETURNED, 0);
        db.insert(TABLE_ITEMS, null, values);
    }
}
