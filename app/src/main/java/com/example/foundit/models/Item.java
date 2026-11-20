package com.example.foundit.models;

import java.io.Serializable;

/**
 * A single lost or found item. Serializable so it can be passed between activities via Intent.
 */
public class Item implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Type { LOST, FOUND }

    private final int id;
    private final String name;
    private final String description;
    private final String category;
    private final String date;
    private final String location;
    private final Type type;

    public Item(int id, String name, String description, String category,
                String date, String location, Type type) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.date = date;
        this.location = location;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getDate() {
        return date;
    }

    public String getLocation() {
        return location;
    }

    public Type getType() {
        return type;
    }
}
