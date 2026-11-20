package com.example.foundit.models;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory sample data used until a real database is added.
 * Items added at runtime are lost when the app process is killed.
 */
public final class FakeData {

    private static final List<Item> ITEMS = new ArrayList<>();
    private static int nextId = 1;

    // Oldest first: addItem() inserts at the top, so the newest ends up first in the list.
    static {
        addItem("Red scarf", "Red wool scarf, lost near the Stone Bridge.",
                "Clothing", "12.11.2026", "Old Bazaar", Item.Type.LOST);
        addItem("Grey backpack", "Grey backpack with a laptop charger and notebooks.",
                "Bag", "14.11.2026", "Skopje City Mall", Item.Type.FOUND);
        addItem("Student ID", "FEIT student index book.",
                "Documents", "15.11.2026", "FEIT Campus", Item.Type.LOST);
        addItem("iPhone 13", "Blue iPhone in a transparent case, found on a bench.",
                "Electronics", "16.11.2026", "City Park", Item.Type.FOUND);
        addItem("Car keys (VW)", "Volkswagen key with a red keychain.",
                "Keys", "17.11.2026", "Macedonia Square", Item.Type.FOUND);
        addItem("Black leather wallet", "Black wallet with ID card and a few bank cards inside.",
                "Wallet", "18.11.2026", "Skopje City Mall", Item.Type.LOST);
    }

    private FakeData() {
    }

    /** Adds a new item at the top of the list (newest first) and returns it. */
    public static Item addItem(String name, String description, String category,
                               String date, String location, Item.Type type) {
        Item item = new Item(nextId++, name, description, category, date, location, type);
        ITEMS.add(0, item);
        return item;
    }

    public static List<Item> getAllItems() {
        return new ArrayList<>(ITEMS);
    }

    public static List<Item> getItemsByType(Item.Type type) {
        List<Item> result = new ArrayList<>();
        for (Item item : ITEMS) {
            if (item.getType() == type) {
                result.add(item);
            }
        }
        return result;
    }

    /** Groups all items by location, keeping the order in which locations first appear. */
    public static Map<String, List<Item>> getItemsGroupedByLocation() {
        Map<String, List<Item>> groups = new LinkedHashMap<>();
        for (Item item : ITEMS) {
            List<Item> group = groups.get(item.getLocation());
            if (group == null) {
                group = new ArrayList<>();
                groups.put(item.getLocation(), group);
            }
            group.add(item);
        }
        return groups;
    }
}
