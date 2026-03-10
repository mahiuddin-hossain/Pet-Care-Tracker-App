package com.suitexen.fluffly.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "walking_exercise_records")
public class WalkingExerciseRecord {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int petId;
    private String activityType;    // Walking, Running, Playing Fetch
    private String startTime;       // e.g., "06:00 AM"
    private int duration;           // in minutes
    private String distance;        // Optional, e.g., "2 km"

    private boolean isCompleted;    // NEW: To track daily status
    private long createdAt;

    public WalkingExerciseRecord() {
        this.createdAt = System.currentTimeMillis();
        this.isCompleted = false; // Default pending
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

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
}