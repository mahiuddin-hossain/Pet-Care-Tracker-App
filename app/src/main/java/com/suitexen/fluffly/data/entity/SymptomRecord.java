package com.suitexen.fluffly.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "symptom_records",
        foreignKeys = @ForeignKey(entity = Pet.class,
                parentColumns = "id",
                childColumns = "petId",
                onDelete = ForeignKey.CASCADE))
public class SymptomRecord {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int petId;
    private long dateTime;          // timestamp
    private String symptom;
    private String duration;
    private String observationNote;
    private String mediaPath;       // photo or video path
    private long createdAt;

    public SymptomRecord(int petId, long dateTime, String symptom, String duration,
                         String observationNote, String mediaPath) {
        this.petId = petId;
        this.dateTime = dateTime;
        this.symptom = symptom;
        this.duration = duration;
        this.observationNote = observationNote;
        this.mediaPath = mediaPath;
        this.createdAt = System.currentTimeMillis();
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

    public long getDateTime() {
        return dateTime;
    }

    public void setDateTime(long dateTime) {
        this.dateTime = dateTime;
    }

    public String getSymptom() {
        return symptom;
    }

    public void setSymptom(String symptom) {
        this.symptom = symptom;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getObservationNote() {
        return observationNote;
    }

    public void setObservationNote(String observationNote) {
        this.observationNote = observationNote;
    }

    public String getMediaPath() {
        return mediaPath;
    }

    public void setMediaPath(String mediaPath) {
        this.mediaPath = mediaPath;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}