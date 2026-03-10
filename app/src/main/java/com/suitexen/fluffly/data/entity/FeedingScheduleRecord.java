package com.suitexen.fluffly.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "feeding_schedule_records")
public class FeedingScheduleRecord {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int petId;
    private String mealName;        // Breakfast, Lunch, Dinner, Snack
    private String time;            // e.g., "08:00 AM"
    private String foodType;        // Dry food, Wet food, Home-made
    private String portionSize;     // e.g., "1 cup", "200g"
    private boolean isFed;          // Status: Mark as Fed
    private long createdAt;

    public FeedingScheduleRecord() {
        this.createdAt = System.currentTimeMillis();
        this.isFed = false;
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

    public String getMealName() {
        return mealName;
    }

    public void setMealName(String mealName) {
        this.mealName = mealName;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getFoodType() {
        return foodType;
    }

    public void setFoodType(String foodType) {
        this.foodType = foodType;
    }

    public String getPortionSize() {
        return portionSize;
    }

    public void setPortionSize(String portionSize) {
        this.portionSize = portionSize;
    }

    public boolean isFed() {
        return isFed;
    }

    public void setFed(boolean fed) {
        isFed = fed;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}