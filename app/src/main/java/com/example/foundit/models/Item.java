package com.example.foundit.models;

/**
 * A single lost or found item, as stored in the "items" table.
 * Activities pass only the id between each other and reload the item from the database.
 */
public class Item {

    public enum Type { LOST, FOUND }

    /**
     * OPEN: still lost / not yet claimed. RESOLVED: matched with the other side (or the owner
     * found it themselves). RETURNED: handed back to the owner.
     */
    public enum Status { OPEN, RESOLVED, RETURNED }

    private long id;
    private String name;
    private String description;
    private String category;
    private String date;
    private String location;
    /** Null when the item has no coordinates. */
    private Double latitude;
    private Double longitude;
    private Type type;
    /** Content URI of the photo as a string, or null. */
    private String photo;
    private Status status = Status.OPEN;
    /** Id of the linked item of the other type (LOST <-> FOUND), or null. */
    private Long matchedItemId;
    /** "dd.MM.yyyy" when the item was resolved, or null while it is open. */
    private String resolvedDate;
    private String ownerUsername;

    public Item() {
    }

    public Item(String name, String description, String category, String date,
                String location, Type type) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.date = date;
        this.location = location;
        this.type = type;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public boolean hasCoordinates() {
        return latitude != null && longitude != null;
    }

    public void setCoordinates(Double latitude, Double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public boolean isOpen() {
        return status == Status.OPEN;
    }

    public Long getMatchedItemId() {
        return matchedItemId;
    }

    public void setMatchedItemId(Long matchedItemId) {
        this.matchedItemId = matchedItemId;
    }

    public String getResolvedDate() {
        return resolvedDate;
    }

    public void setResolvedDate(String resolvedDate) {
        this.resolvedDate = resolvedDate;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }
}
