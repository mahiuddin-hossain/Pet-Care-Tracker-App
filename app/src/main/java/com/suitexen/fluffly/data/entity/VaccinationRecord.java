package com.suitexen.fluffly.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "vaccination_records",
        foreignKeys = @ForeignKey(entity = Pet.class,
                parentColumns = "id",
                childColumns = "petId",
                onDelete = ForeignKey.CASCADE))

public class VaccinationRecord {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int petId;
    private String vaccineName;
    private long dateAdministered;  // timestamp
    private long nextDueDate;       // timestamp
    private String vetClinicName;
    private String certificatePhotoPath;
    private long createdAt;

    public VaccinationRecord(int petId, String vaccineName, long dateAdministered,
                             long nextDueDate, String vetClinicName, String certificatePhotoPath) {
        this.petId = petId;
        this.vaccineName = vaccineName;
        this.dateAdministered = dateAdministered;
        this.nextDueDate = nextDueDate;
        this.vetClinicName = vetClinicName;
        this.certificatePhotoPath = certificatePhotoPath;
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

    public String getVaccineName() {
        return vaccineName;
    }

    public void setVaccineName(String vaccineName) {
        this.vaccineName = vaccineName;
    }

    public long getDateAdministered() {
        return dateAdministered;
    }

    public void setDateAdministered(long dateAdministered) {
        this.dateAdministered = dateAdministered;
    }

    public long getNextDueDate() {
        return nextDueDate;
    }

    public void setNextDueDate(long nextDueDate) {
        this.nextDueDate = nextDueDate;
    }

    public String getVetClinicName() {
        return vetClinicName;
    }

    public void setVetClinicName(String vetClinicName) {
        this.vetClinicName = vetClinicName;
    }

    public String getCertificatePhotoPath() {
        return certificatePhotoPath;
    }

    public void setCertificatePhotoPath(String certificatePhotoPath) {
        this.certificatePhotoPath = certificatePhotoPath;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}