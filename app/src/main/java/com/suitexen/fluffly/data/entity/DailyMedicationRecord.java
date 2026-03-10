package com.suitexen.fluffly.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "daily_medication_records")
public class DailyMedicationRecord {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int petId;
    private String medicineName;    // Auto-fetch from Health section
    private String time;            // Dose time
    private boolean isTaken;        // Status: Taken or Missed
    private long createdAt;

    public DailyMedicationRecord() {
        this.createdAt = System.currentTimeMillis();
        this.isTaken = false;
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

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public boolean isTaken() {
        return isTaken;
    }

    public void setTaken(boolean taken) {
        isTaken = taken;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}