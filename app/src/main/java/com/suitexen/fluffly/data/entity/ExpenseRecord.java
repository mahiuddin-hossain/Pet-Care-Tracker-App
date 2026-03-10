package com.suitexen.fluffly.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "expense_records")
public class ExpenseRecord {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int petId;
    private String category; // Food, Medical, Toys, Gear
    private double amount;
    private long date;       // Timestamp
    private String note;

    // Constructors, Getters, Setters
    public ExpenseRecord() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPetId() { return petId; }
    public void setPetId(int petId) { this.petId = petId; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}