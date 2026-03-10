package com.suitexen.fluffly.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "daily_grooming_records")
public class DailyGroomingRecord {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int petId;
    private String taskName;        // Teeth brushing, Brushing fur
    private String frequency;       // Changed to String: "Daily", "Weekly", "Monthly"
    private String reminder;        // Time: "08:00 AM"
    private boolean isCompleted;    // Checkbox status
    private long createdAt;

    public DailyGroomingRecord() {
        this.createdAt = System.currentTimeMillis();
        this.isCompleted = false;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPetId() { return petId; }
    public void setPetId(int petId) { this.petId = petId; }

    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }

    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }

    public String getReminder() { return reminder; }
    public void setReminder(String reminder) { this.reminder = reminder; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}