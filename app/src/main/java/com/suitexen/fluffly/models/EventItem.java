package com.suitexen.fluffly.models;

import java.io.Serializable;
import java.util.Date;

public class EventItem implements Serializable {
    private int id;
    private String title;       // e.g. "Vaccine: Rabies", "Apoquel"
    private String description; // e.g. "Administered at clinic", "Dosage: 1 pill"
    private String type;        // "Health", "Medication", "Routine"
    private Date date;          // Specific date for this event instance
    private boolean isCompleted;

    public EventItem(int id, String title, String description, String type, Date date, boolean isCompleted) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.type = type;
        this.date = date;
        this.isCompleted = isCompleted;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
}