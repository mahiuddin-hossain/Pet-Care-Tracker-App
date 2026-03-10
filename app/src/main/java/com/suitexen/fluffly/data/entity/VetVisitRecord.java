package com.suitexen.fluffly.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "vet_visit_records",
        foreignKeys = @ForeignKey(entity = Pet.class,
                parentColumns = "id",
                childColumns = "petId",
                onDelete = ForeignKey.CASCADE))
public class VetVisitRecord {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int petId;
    private String vetName;
    private long visitDate;         // timestamp
    private String reasonForVisit;
    private String diagnosis;
    private String prescriptionPhotoPath;
    private double totalCost;
    private long createdAt;

    public VetVisitRecord(int petId, String vetName, long visitDate, String reasonForVisit,
                          String diagnosis, String prescriptionPhotoPath, double totalCost) {
        this.petId = petId;
        this.vetName = vetName;
        this.visitDate = visitDate;
        this.reasonForVisit = reasonForVisit;
        this.diagnosis = diagnosis;
        this.prescriptionPhotoPath = prescriptionPhotoPath;
        this.totalCost = totalCost;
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

    public String getVetName() {
        return vetName;
    }

    public void setVetName(String vetName) {
        this.vetName = vetName;
    }

    public long getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(long visitDate) {
        this.visitDate = visitDate;
    }

    public String getReasonForVisit() {
        return reasonForVisit;
    }

    public void setReasonForVisit(String reasonForVisit) {
        this.reasonForVisit = reasonForVisit;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getPrescriptionPhotoPath() {
        return prescriptionPhotoPath;
    }

    public void setPrescriptionPhotoPath(String prescriptionPhotoPath) {
        this.prescriptionPhotoPath = prescriptionPhotoPath;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}