package com.example.hall_management_app;

import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;

public class SupabaseManager {
    private final OkHttpClient client;
    private static SupabaseManager instance;
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private SupabaseManager() {
        client = new OkHttpClient();
    }

    public static synchronized SupabaseManager getInstance() {
        if (instance == null) {
            instance = new SupabaseManager();
        }
        return instance;
    }

    public void insertData(String table, String jsonData, Callback callback) {
        String url = SupabaseConfig.URL + "/rest/v1/" + table;

        RequestBody body = RequestBody.create(jsonData, JSON);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("apikey", SupabaseConfig.API_KEY)
                .addHeader("Authorization", "Bearer " + SupabaseConfig.API_KEY)
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=minimal")
                .build();

        client.newCall(request).enqueue(callback);
    }

    public void updateData(String table, String idQuery, String jsonData, Callback callback) {
        String url = SupabaseConfig.URL + "/rest/v1/" + table + "?" + idQuery;

        RequestBody body = RequestBody.create(jsonData, JSON);
        Request request = new Request.Builder()
                .url(url)
                .patch(body)
                .addHeader("apikey", SupabaseConfig.API_KEY)
                .addHeader("Authorization", "Bearer " + SupabaseConfig.API_KEY)
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .build();

        client.newCall(request).enqueue(callback);
    }

    public void deleteData(String table, String idQuery, Callback callback) {
        String url = SupabaseConfig.URL + "/rest/v1/" + table + "?" + idQuery;

        Request request = new Request.Builder()
                .url(url)
                .delete()
                .addHeader("apikey", SupabaseConfig.API_KEY)
                .addHeader("Authorization", "Bearer " + SupabaseConfig.API_KEY)
                .build();

        client.newCall(request).enqueue(callback);
    }

    public void fetchData(String table, Callback callback) {
        // Ensure select=* is present, and handle if table already has queries
        String separator = table.contains("?") ? "&" : "?";
        String url = SupabaseConfig.URL + "/rest/v1/" + table + separator + "select=*";

        Request request = new Request.Builder()
                .url(url)
                .addHeader("apikey", SupabaseConfig.API_KEY)
                .addHeader("Authorization", "Bearer " + SupabaseConfig.API_KEY)
                .build();

        client.newCall(request).enqueue(callback);
    }

    public void queryData(String table, String query, Callback callback) {
        // Ensure select=* is included in query if not present
        if (!query.contains("select=")) {
            query += "&select=*";
        }
        String url = SupabaseConfig.URL + "/rest/v1/" + table + "?" + query;

        Request request = new Request.Builder()
                .url(url)
                .addHeader("apikey", SupabaseConfig.API_KEY)
                .addHeader("Authorization", "Bearer " + SupabaseConfig.API_KEY)
                .build();

        client.newCall(request).enqueue(callback);
    }
}
