package com.example.hall_management_app;

public class LostFoundItem {
    private String id;
    private String title;
    private String description;
    private String type; // "Lost" or "Found"
    private String contact;
    private String created_at;

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getType() { return type; }
    public String getContact() { return contact; }
    public String getCreatedAt() { return created_at; }
}
