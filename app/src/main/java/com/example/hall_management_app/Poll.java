package com.example.hall_management_app;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.List;

public class Poll {
    private String id;
    private String question;
    private List<String> options;
    private JsonElement votes; 
    private List<String> voters; // List of student IDs who have voted
    private String created_at;

    public String getId() { return id; }
    public String getQuestion() { return question; }
    public List<String> getOptions() { return options; }
    public List<String> getVoters() { 
        return voters != null ? voters : new ArrayList<>(); 
    }
    public List<Integer> getVotes() {
        List<Integer> intVotes = new ArrayList<>();
        if (votes != null && votes.isJsonArray()) {
            JsonArray array = votes.getAsJsonArray();
            for (JsonElement e : array) {
                try {
                    intVotes.add(e.getAsInt());
                } catch (Exception ex) {
                    intVotes.add(0);
                }
            }
        } 
        
        // Ensure votes list matches options size
        if (options != null) {
            while (intVotes.size() < options.size()) {
                intVotes.add(0);
            }
        }
        return intVotes;
    }
    public String getCreatedAt() { return created_at; }
}
