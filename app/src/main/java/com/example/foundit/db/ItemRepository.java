package com.example.foundit.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.example.foundit.models.Item;

import java.util.ArrayList;
import java.util.Collections;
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

    /** Status filter for lists: everything, only open, or only resolved/returned items. */
    public enum StatusFilter { ALL, OPEN, RESOLVED }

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

    /** Items whose name or location contains the text (case-insensitive). */
    public List<Item> searchByName(String text) {
        return search(text, null, null);
    }

    /** Items reported by this user, newest first. */
    public List<Item> getByOwner(String username) {
        return query(COL_OWNER + " = ?", new String[]{username});
    }

    public List<Item> filterByCategory(String category) {
        return search(null, category, null);
    }

    /** @param date in the app's "dd.MM.yyyy" format */
    public List<Item> filterByDate(String date) {
        return search(null, null, date);
    }

    public List<Item> search(@Nullable String nameText, @Nullable String category,
                             @Nullable String date) {
        return search(nameText, category, date, StatusFilter.ALL);
    }

    /**
     * Combined search; any argument that is null or empty (or ALL) is ignored.
     * The text is matched against both the name and the location.
     */
    public List<Item> search(@Nullable String nameText, @Nullable String category,
                             @Nullable String date, StatusFilter statusFilter) {
        List<String> conditions = new ArrayList<>();
        List<String> args = new ArrayList<>();
        if (!TextUtils.isEmpty(nameText)) {
            conditions.add("(" + COL_NAME + " LIKE ? OR " + COL_LOCATION + " LIKE ?)");
            args.add("%" + nameText + "%");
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
        if (statusFilter == StatusFilter.OPEN) {
            conditions.add(COL_STATUS + " = ?");
            args.add(Item.Status.OPEN.name());
        } else if (statusFilter == StatusFilter.RESOLVED) {
            // Returned items are resolved too.
            conditions.add(COL_STATUS + " != ?");
            args.add(Item.Status.OPEN.name());
        }
        if (conditions.isEmpty()) {
            return getAll();
        }
        return query(TextUtils.join(" AND ", conditions), args.toArray(new String[0]));
    }

    /**
     * OPEN items of the other type that could match the given item (FOUND items for a LOST
     * one and the other way round). Items of the same category come first, then newest first.
     */
    public List<Item> getMatchCandidates(Item item) {
        Item.Type otherType = item.getType() == Item.Type.LOST ? Item.Type.FOUND : Item.Type.LOST;
        List<Item> candidates = query(COL_TYPE + " = ? AND " + COL_STATUS + " = ?",
                new String[]{otherType.name(), Item.Status.OPEN.name()});
        String category = item.getCategory();
        List<Item> sameCategory = new ArrayList<>();
        List<Item> others = new ArrayList<>();
        for (Item candidate : candidates) {
            if (category != null && category.equals(candidate.getCategory())) {
                sameCategory.add(candidate);
            } else {
                others.add(candidate);
            }
        }
        sameCategory.addAll(others);
        return Collections.unmodifiableList(sameCategory);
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

    /**
     * Marks the item RESOLVED on the given date. With a matchedId, the two items are linked to
     * each other and the matched item is set to RESOLVED too. Returns false (and changes
     * nothing) if either item is missing or no longer OPEN.
     */
    public boolean resolve(long itemId, @Nullable Long matchedId, String date) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            if (!setResolved(db, itemId, matchedId, date)) {
                return false;
            }
            if (matchedId != null && !setResolved(db, matchedId, itemId, date)) {
                return false;
            }
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    private static boolean setResolved(SQLiteDatabase db, long id, @Nullable Long matchedId,
                                       String date) {
        ContentValues values = new ContentValues();
        values.put(COL_STATUS, Item.Status.RESOLVED.name());
        values.put(COL_MATCHED_ITEM_ID, matchedId);
        values.put(COL_RESOLVED_DATE, date);
        return db.update(TABLE_ITEMS, values, COL_ID + " = ? AND " + COL_STATUS + " = ?",
                new String[]{String.valueOf(id), Item.Status.OPEN.name()}) > 0;
    }

    /**
     * Sets the item, and the item it is matched with (if any), to RETURNED.
     * Returns true if the item was changed.
     */
    public boolean markReturned(Item item) {
        ContentValues values = new ContentValues();
        values.put(COL_STATUS, Item.Status.RETURNED.name());
        values.put(COL_RETURNED, 1);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            boolean changed = db.update(TABLE_ITEMS, values, COL_ID + " = ?",
                    new String[]{String.valueOf(item.getId())}) > 0;
            if (changed && item.getMatchedItemId() != null) {
                db.update(TABLE_ITEMS, values, COL_ID + " = ?",
                        new String[]{String.valueOf(item.getMatchedItemId())});
            }
            db.setTransactionSuccessful();
            return changed;
        } finally {
            db.endTransaction();
        }
    }

    // ---- Delete ----

    /** Deletes the item; an item it was matched with keeps its status but loses the link. */
    public boolean delete(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues unlink = new ContentValues();
            unlink.putNull(COL_MATCHED_ITEM_ID);
            db.update(TABLE_ITEMS, unlink, COL_MATCHED_ITEM_ID + " = ?",
                    new String[]{String.valueOf(id)});
            boolean deleted = db.delete(TABLE_ITEMS,
                    COL_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
            db.setTransactionSuccessful();
            return deleted;
        } finally {
            db.endTransaction();
        }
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

    /**
     * The fields the add/edit form owns. Status, match and resolved date are left out: they
     * are only changed by resolve() / markReturned(), and new rows get the DB default OPEN.
     */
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
        item.setStatus(Item.Status.valueOf(c.getString(c.getColumnIndexOrThrow(COL_STATUS))));
        int matchedIndex = c.getColumnIndexOrThrow(COL_MATCHED_ITEM_ID);
        item.setMatchedItemId(c.isNull(matchedIndex) ? null : c.getLong(matchedIndex));
        item.setResolvedDate(c.getString(c.getColumnIndexOrThrow(COL_RESOLVED_DATE)));
        item.setOwnerUsername(c.getString(c.getColumnIndexOrThrow(COL_OWNER)));
        return item;
    }
}
