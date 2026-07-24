package com.example.hall_management_app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class AdminComplaintsFragment extends Fragment implements ComplaintAdapter.OnComplaintClickListener {

    private RecyclerView rvComplaints;
    private ComplaintAdapter adapter;
    private List<Complaint> complaintList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_complaints, container, false);

        rvComplaints = view.findViewById(R.id.rvAdminComplaints);
        rvComplaints.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ComplaintAdapter(complaintList);
        adapter.setOnComplaintClickListener(this);
        rvComplaints.setAdapter(adapter);

        fetchAllComplaints();

        return view;
    }

    private void fetchAllComplaints() {
        SupabaseManager.getInstance().fetchData("complaints?order=created_at.desc", new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Error fetching data", Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    String json = response.body().string();
                    List<Complaint> fetched = new Gson().fromJson(json, new TypeToken<List<Complaint>>(){}.getType());
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            complaintList.clear();
                            complaintList.addAll(fetched);
                            adapter.notifyDataSetChanged();
                        });
                    }
                }
            }
        });
    }

    @Override
    public void onComplaintClick(Complaint complaint) {
        new AlertDialog.Builder(getContext())
                .setTitle("Update Status")
                .setMessage("What is the current status of this complaint?")
                .setPositiveButton("Resolved", (dialog, which) -> updateStatus(complaint, "resolved"))
                .setNegativeButton("Accept", (dialog, which) -> updateStatus(complaint, "accepted"))
                .setNeutralButton("Cancel", null)
                .show();
    }

    private void updateStatus(Complaint complaint, String newStatus) {
        Map<String, String> data = new HashMap<>();
        data.put("status", newStatus);
        String json = new Gson().toJson(data);

        String idQuery = "id=eq." + complaint.getId();

        SupabaseManager.getInstance().updateData("complaints", idQuery, json, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Update Failed", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String responseData = response.body() != null ? response.body().string() : "";
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (response.isSuccessful()) {
                            Toast.makeText(getContext(), "Status Updated to " + newStatus, Toast.LENGTH_SHORT).show();
                            fetchAllComplaints();
                        } else {
                            // Show the error reason from Supabase if update fails
                            Toast.makeText(getContext(), "Update Failed: " + response.code(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        });
    }
}
