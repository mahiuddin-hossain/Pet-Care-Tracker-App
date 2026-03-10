package com.suitexen.fluffly.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "event_records")
public class EventRecord {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int petId;
    private String eventTitle;
    private String eventDescription;
    private long eventDate;         // Timestamp for the event date
    private String eventTime;       // e.g., "09:00 AM"
    private String eventType;       // e.g., "Vet Visit", "Vaccination", "Grooming", "Custom"
    private boolean isCompleted;
    private boolean hasReminder;
    private long createdAt;

    public EventRecord() {
        this.createdAt = System.currentTimeMillis();
        this.isCompleted = false;
        this.hasReminder = false;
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

    public String getEventTitle() {
        return eventTitle;
    }

    public void setEventTitle(String eventTitle) {
        this.eventTitle = eventTitle;
    }

    public String getEventDescription() {
        return eventDescription;
    }

    public void setEventDescription(String eventDescription) {
        this.eventDescription = eventDescription;
    }

    public long getEventDate() {
        return eventDate;
    }

    public void setEventDate(long eventDate) {
        this.eventDate = eventDate;
    }

    public String getEventTime() {
        return eventTime;
    }

    public void setEventTime(String eventTime) {
        this.eventTime = eventTime;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public boolean isHasReminder() {
        return hasReminder;
    }

    public void setHasReminder(boolean hasReminder) {
        this.hasReminder = hasReminder;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    // ============================================================
    // COMPATIBILITY METHODS FOR PDF EXPORTER
    // These allow PetDataExporter to work without modification
    // ============================================================

    /**
     * Compatibility getter for title (maps to eventTitle)
     * Used by PetDataExporter
     */
    public String getTitle() {
        return eventTitle;
    }

    public void setTitle(String title) {
        this.eventTitle = title;
    }

    /**
     * Compatibility getter for date (maps to eventDate)
     * Used by PetDataExporter
     */
    public long getDate() {
        return eventDate;
    }

    public void setDate(long date) {
        this.eventDate = date;
    }

    /**
     * Compatibility getter for time (maps to eventTime)
     * Used by PetDataExporter
     */
    public String getTime() {
        return eventTime;
    }

    public void setTime(String time) {
        this.eventTime = time;
    }

    /**
     * Compatibility getter for note (maps to eventDescription)
     * Used by PetDataExporter
     */
    public String getNote() {
        return eventDescription;
    }

    public void setNote(String note) {
        this.eventDescription = note;
    }
}