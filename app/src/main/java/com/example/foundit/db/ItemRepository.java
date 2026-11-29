package com.example.foundit.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.example.foundit.models.Item;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.example.foundit.db.DatabaseHelper.*;

/**
 * All reads and writes of the "items" table (insert, query, update, delete).
 * Lists are returned newest first.
 */
public class ItemRepository {

    private static final String ORDER_NEWEST_FIRST = COL_ID + " DESC";

    private final DatabaseHelper dbHelper;

    public ItemRepository(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    // ---- Create ----

    /** Inserts the item and returns its new id (-1 on error). The id is also set on the item. */
    public long insert(Item item) {
        long id = dbHelper.getWritableDatabase().insert(TABLE_ITEMS, null, toValues(item));
        item.setId(id);
        return id;
    }

    // ---- Read ----

    public List<Item> getAll() {
        return query(null, null);
    }

    public List<Item> getByType(Item.Type type) {
        return query(COL_TYPE + " = ?", new String[]{type.name()});
    }

    @Nullable
    public Item getById(long id) {
        List<Item> result = query(COL_ID + " = ?", new String[]{String.valueOf(id)});
        return result.isEmpty() ? null : result.get(0);
    }

    /** Items whose name contains the text (case-insensitive). */
    public List<Item> searchByName(String text) {
        return search(text, null, null);
    }

    public List<Item> filterByCategory(String category) {
        return search(null, category, null);
    }

    /** @param date in the app's "dd.MM.yyyy" format */
    public List<Item> filterByDate(String date) {
        return search(null, null, date);
    }

    /** Combined search; any argument that is null or empty is ignored. */
    public List<Item> search(@Nullable String nameText, @Nullable String category,
                             @Nullable String date) {
        List<String> conditions = new ArrayList<>();
        List<String> args = new ArrayList<>();
        if (!TextUtils.isEmpty(nameText)) {
            conditions.add(COL_NAME + " LIKE ?");
            args.add("%" + nameText + "%");
        }
        if (!TextUtils.isEmpty(category)) {
            conditions.add(COL_CATEGORY + " = ?");
            args.add(category);
        }
        if (!TextUtils.isEmpty(date)) {
            conditions.add(COL_DATE + " = ?");
            args.add(date);
        }
        if (conditions.isEmpty()) {
            return getAll();
        }
        return query(TextUtils.join(" AND ", conditions), args.toArray(new String[0]));
    }

    /** Groups all items by their location text, keeping the newest-first order. */
    public Map<String, List<Item>> getItemsGroupedByLocation() {
        Map<String, List<Item>> groups = new LinkedHashMap<>();
        for (Item item : getAll()) {
            List<Item> group = groups.get(item.getLocation());
            if (group == null) {
                group = new ArrayList<>();
                groups.put(item.getLocation(), group);
            }
            group.add(item);
        }
        return groups;
    }

    // ---- Update ----

    /** Saves all fields of the item. Returns true if a row was changed. */
    public boolean update(Item item) {
        return dbHelper.getWritableDatabase().update(TABLE_ITEMS, toValues(item),
                COL_ID + " = ?", new String[]{String.valueOf(item.getId())}) > 0;
    }

    public boolean markReturned(long id) {
        ContentValues values = new ContentValues();
        values.put(COL_RETURNED, 1);
        return dbHelper.getWritableDatabase().update(TABLE_ITEMS, values,
                COL_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
    }

    // ---- Delete ----

    public boolean delete(long id) {
        return dbHelper.getWritableDatabase().delete(TABLE_ITEMS,
                COL_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
    }

    // ---- Helpers ----

    private List<Item> query(@Nullable String selection, @Nullable String[] args) {
        List<Item> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_ITEMS, null, selection, args,
                null, null, ORDER_NEWEST_FIRST)) {
            while (cursor.moveToNext()) {
                items.add(fromCursor(cursor));
            }
        }
        return items;
    }

    private static ContentValues toValues(Item item) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, item.getName());
        values.put(COL_DESCRIPTION, item.getDescription());
        values.put(COL_CATEGORY, item.getCategory());
        values.put(COL_DATE, item.getDate());
        values.put(COL_LOCATION, item.getLocation());
        values.put(COL_LATITUDE, item.getLatitude());
        values.put(COL_LONGITUDE, item.getLongitude());
        values.put(COL_TYPE, item.getType().name());
        values.put(COL_PHOTO, item.getPhoto());
        values.put(COL_RETURNED, item.isReturned() ? 1 : 0);
        values.put(COL_OWNER, item.getOwnerUsername());
        return values;
    }

    private static Item fromCursor(Cursor c) {
        Item item = new Item();
        item.setId(c.getLong(c.getColumnIndexOrThrow(COL_ID)));
        item.setName(c.getString(c.getColumnIndexOrThrow(COL_NAME)));
        item.setDescription(c.getString(c.getColumnIndexOrThrow(COL_DESCRIPTION)));
        item.setCategory(c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)));
        item.setDate(c.getString(c.getColumnIndexOrThrow(COL_DATE)));
        item.setLocation(c.getString(c.getColumnIndexOrThrow(COL_LOCATION)));
        int latIndex = c.getColumnIndexOrThrow(COL_LATITUDE);
        int lngIndex = c.getColumnIndexOrThrow(COL_LONGITUDE);
        if (!c.isNull(latIndex) && !c.isNull(lngIndex)) {
            item.setCoordinates(c.getDouble(latIndex), c.getDouble(lngIndex));
        }
        item.setType(Item.Type.valueOf(c.getString(c.getColumnIndexOrThrow(COL_TYPE))));
        item.setPhoto(c.getString(c.getColumnIndexOrThrow(COL_PHOTO)));
        item.setReturned(c.getInt(c.getColumnIndexOrThrow(COL_RETURNED)) == 1);
        item.setOwnerUsername(c.getString(c.getColumnIndexOrThrow(COL_OWNER)));
        return item;
    }
}
