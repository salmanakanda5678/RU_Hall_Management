package com.example.hall_management_app;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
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

public class ComplaintsFragment extends Fragment {

    private Spinner spinnerCategory;
    private EditText etDesc;
    private Button btnSubmit;
    private RecyclerView rvComplaints;
    private ComplaintAdapter adapter;
    private List<Complaint> complaintList = new ArrayList<>();
    private String studentId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_complaints, container, false);

        studentId = getContext().getSharedPreferences("UserSession", Context.MODE_PRIVATE).getString("student_id", "");

        initViews(view);
        setupRecyclerView();

        btnSubmit.setOnClickListener(v -> submitComplaint());
        fetchMyComplaints();

        return view;
    }

    private void initViews(View v) {
        spinnerCategory = v.findViewById(R.id.spinnerCategory);
        etDesc = v.findViewById(R.id.etComplaintDesc);
        btnSubmit = v.findViewById(R.id.btnSubmitComplaint);
        rvComplaints = v.findViewById(R.id.rvComplaints);
    }

    private void setupRecyclerView() {
        rvComplaints.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ComplaintAdapter(complaintList);
        rvComplaints.setAdapter(adapter);
    }

    private void submitComplaint() {
        String category = spinnerCategory.getSelectedItem().toString();
        String desc = etDesc.getText().toString();

        if (desc.isEmpty()) {
            Toast.makeText(getContext(), "Please describe the issue", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> data = new HashMap<>();
        data.put("student_id", studentId);
        data.put("category", category);
        data.put("description", desc);

        String json = new Gson().toJson(data);

        SupabaseManager.getInstance().insertData("complaints", json, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Failed to submit", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                getActivity().runOnUiThread(() -> {
                    if (response.isSuccessful()) {
                        Toast.makeText(getContext(), "Complaint Submitted!", Toast.LENGTH_SHORT).show();
                        etDesc.setText("");
                        fetchMyComplaints();
                    }
                });
            }
        });
    }

    private void fetchMyComplaints() {
        String query = "student_id=eq." + studentId + "&order=created_at.desc";
        SupabaseManager.getInstance().queryData("complaints", query, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {}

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
}
