package com.suitexen.fluffly.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "allergy_records",
        foreignKeys = @ForeignKey(entity = Pet.class,
                parentColumns = "id",
                childColumns = "petId",
                onDelete = ForeignKey.CASCADE))
public class AllergyRecord {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int petId;
    private String allergenName;
    private String allergyType;     // "Food", "Environmental", "Medication"
    private String severity;        // "Low", "Medium", "High/Emergency"
    private String reactionDetails;
    private long createdAt;

    public AllergyRecord(int petId, String allergenName, String allergyType,
                         String severity, String reactionDetails) {
        this.petId = petId;
        this.allergenName = allergenName;
        this.allergyType = allergyType;
        this.severity = severity;
        this.reactionDetails = reactionDetails;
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

    public String getAllergenName() {
        return allergenName;
    }

    public void setAllergenName(String allergenName) {
        this.allergenName = allergenName;
    }

    public String getAllergyType() {
        return allergyType;
    }

    public void setAllergyType(String allergyType) {
        this.allergyType = allergyType;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getReactionDetails() {
        return reactionDetails;
    }

    public void setReactionDetails(String reactionDetails) {
        this.reactionDetails = reactionDetails;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}