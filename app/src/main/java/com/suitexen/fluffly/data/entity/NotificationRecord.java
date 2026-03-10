package com.suitexen.fluffly.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notification_records")
public class NotificationRecord {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int petId;
    private String petName;
    private String title;
    private String message;
    private String type;        // e.g., VACCINATION, FEEDING
    private long timestamp;     // When it was triggered
    private boolean isViewed;   // Read/Unread status

    // Constructor with parameters
    public NotificationRecord(int petId, String petName, String title, String message, String type, long timestamp) {
        this.petId = petId;
        this.petName = petName;
        this.title = title;
        this.message = message;
        this.type = type;
        this.timestamp = timestamp;
        this.isViewed = false; // Default unread
    }

    // Default constructor (required by Room)
    public NotificationRecord() {
        this.timestamp = System.currentTimeMillis();
        this.isViewed = false;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPetId() {
        return petId;
    }

    public void setPetId(int petId) {
        this.petId = petId;
    }

    public String getPetName() {
        return petName;
    }

    public void setPetName(String petName) {
        this.petName = petName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isViewed() {
        return isViewed;
    }

    public void setViewed(boolean viewed) {
        isViewed = viewed;
    }
}