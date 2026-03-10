package com.suitexen.fluffly.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "pets")
public class Pet {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String petType; // Renamed from 'species' to match AddPetActivity usage
    private String breed;
    private int age;
    private String gender;
    private String imagePath;
    private boolean isSelected;
    private long createdAt;

    // New fields
    private double currentWeight;  // in kg
    private String weightUnit;     // "kg" or "lbs"
    private String birthday;       // Format: "dd/MM/yyyy"
    private String colorMarkings;  // Pet's color/markings
    private String microchipId;    // Microchip identification
    private double height;         // in cm
    private String heightUnit;     // "cm" or "inches"

    // Constructor used by Room and the App
    public Pet(String name, String petType, String breed, int age, String gender, String imagePath) {
        this.name = name;
        this.petType = petType;
        this.breed = breed;
        this.age = age;
        this.gender = gender;
        this.imagePath = imagePath;
        this.isSelected = false;
        this.createdAt = System.currentTimeMillis();

        // Default values for new fields to avoid NullPointerExceptions
        this.currentWeight = 0.0;
        this.weightUnit = "kg";
        this.birthday = "";
        this.colorMarkings = "";
        this.microchipId = "";
        this.height = 0.0;
        this.heightUnit = "cm";
    }

    // Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPetType() {
        return petType;
    }

    public void setPetType(String petType) {
        this.petType = petType;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    // New field Getters and Setters

    public double getCurrentWeight() {
        return currentWeight;
    }

    public void setCurrentWeight(double currentWeight) {
        this.currentWeight = currentWeight;
    }

    public String getWeightUnit() {
        return weightUnit;
    }

    public void setWeightUnit(String weightUnit) {
        this.weightUnit = weightUnit;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getColorMarkings() {
        return colorMarkings;
    }

    public void setColorMarkings(String colorMarkings) {
        this.colorMarkings = colorMarkings;
    }

    public String getMicrochipId() {
        return microchipId;
    }

    public void setMicrochipId(String microchipId) {
        this.microchipId = microchipId;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public String getHeightUnit() {
        return heightUnit;
    }

    public void setHeightUnit(String heightUnit) {
        this.heightUnit = heightUnit;
    }
}