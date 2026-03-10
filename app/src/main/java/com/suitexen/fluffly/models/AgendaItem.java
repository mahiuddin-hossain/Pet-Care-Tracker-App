package com.suitexen.fluffly.models;

public class AgendaItem {

    public static final String TYPE_FEEDING = "feeding";
    public static final String TYPE_EXERCISE = "exercise";
    public static final String TYPE_GROOMING = "grooming";
    public static final String TYPE_MEDICATION = "medication";
    public static final String TYPE_PLAYTIME = "playtime";

    public static final String STATUS_COMPLETED = "completed";
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_UPCOMING = "upcoming";

    private int id;
    private String type;
    private String title;
    private String time;
    private String description;
    private String status;
    private String color;

    public AgendaItem(int id, String type, String title, String time, String description, String status, String color) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.time = time;
        this.description = description;
        this.status = status;
        this.color = color;
    }

    // Getters
    public int getId() { return id; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getTime() { return time; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getColor() { return color; }

    public void setStatus(String status) { this.status = status; }
}