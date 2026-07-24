package com.example.hall_management_app;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.gson.Gson;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class ApplyHallFragment extends Fragment {

    private EditText etHomeDistrict, etCgpa, etStudyYear, etNid;
    private Spinner spinnerRoomType;
    private Button btnSubmit;
    private TextView tvStatus;
    private String studentId, fullName;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_apply_hall, container, false);

        studentId = getContext().getSharedPreferences("UserSession", Context.MODE_PRIVATE).getString("student_id", "");
        fullName = getContext().getSharedPreferences("UserSession", Context.MODE_PRIVATE).getString("full_name", "");

        etHomeDistrict = view.findViewById(R.id.etHomeDistrict);
        etCgpa = view.findViewById(R.id.etCgpa);
        etStudyYear = view.findViewById(R.id.etStudyYear);
        etNid = view.findViewById(R.id.etNid);
        spinnerRoomType = view.findViewById(R.id.spinnerRoomType);
        btnSubmit = view.findViewById(R.id.btnSubmitApplication);
        tvStatus = view.findViewById(R.id.tvApplicationStatus);

        btnSubmit.setOnClickListener(v -> submitApplication());

        return view;
    }

    private void submitApplication() {
        String district = etHomeDistrict.getText().toString();
        String cgpa = etCgpa.getText().toString();
        String year = etStudyYear.getText().toString();
        String nid = etNid.getText().toString();
        String roomType = spinnerRoomType.getSelectedItem().toString();

        if (district.isEmpty() || cgpa.isEmpty() || year.isEmpty() || nid.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all the fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("student_id", studentId);
        data.put("full_name", fullName);
        data.put("home_district", district);
        data.put("cgpa", Double.parseDouble(cgpa));
        data.put("study_year", year);
        data.put("nid_number", nid);
        data.put("room_type", roomType);

        String json = new Gson().toJson(data);

        SupabaseManager.getInstance().insertData("hall_applications", json, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Submission failed", Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (response.isSuccessful()) {
                            Toast.makeText(getContext(), "Application Submitted Successfully!", Toast.LENGTH_LONG).show();
                            btnSubmit.setEnabled(false);
                            tvStatus.setVisibility(View.VISIBLE);
                            tvStatus.setText("Status: Pending Approval");
                        } else {
                            Toast.makeText(getContext(), "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        });
    }
}
