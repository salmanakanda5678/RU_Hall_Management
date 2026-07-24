package com.example.hall_management_app;

public class Complaint {
    private int id;
    private String student_id;
    private String category;
    private String description;
    private String status;
    private String created_at;

    public int getId() { return id; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return created_at; }
}
