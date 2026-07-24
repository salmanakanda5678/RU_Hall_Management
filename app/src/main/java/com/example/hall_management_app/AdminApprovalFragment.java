package com.example.hall_management_app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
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

public class AdminApprovalFragment extends Fragment implements StudentAdapter.OnStudentClickListener {

    private RecyclerView rvStudents;
    private StudentAdapter adapter;
    private List<Map<String, Object>> studentList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_complaints, container, false); // reuse layout

        // Update Title to be correct for this fragment
        if (view instanceof LinearLayout) {
            View child = ((LinearLayout) view).getChildAt(0);
            if (child instanceof TextView) {
                ((TextView) child).setText("Student Approval Requests");
            }
        }

        rvStudents = view.findViewById(R.id.rvAdminComplaints); // reuse recyclerview
        rvStudents.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new StudentAdapter(studentList, this);
        rvStudents.setAdapter(adapter);

        fetchAllStudents();
        return view;
    }

    private void fetchAllStudents() {
        // Sort by status so pending is at top, then by name
        String query = "order=status.desc,full_name.asc"; 
        SupabaseManager.getInstance().queryData("students", query, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Error fetching data: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    String responseBody = response.body().string();
                    List<Map<String, Object>> list = new Gson().fromJson(responseBody, new TypeToken<List<Map<String, Object>>>(){}.getType());
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            studentList.clear();
                            studentList.addAll(list);
                            adapter.notifyDataSetChanged();
                        });
                    }
                } else {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Fetch failed: " + response.code(), Toast.LENGTH_SHORT).show());
                    }
                }
            }
        });
    }

    @Override
    public void onStudentClick(Map<String, Object> student) {
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final EditText etHall = new EditText(getContext());
        etHall.setHint("Hall Name (e.g. Shaheed Smrity)");
        layout.addView(etHall);

        final EditText etRoom = new EditText(getContext());
        etRoom.setHint("Room No (e.g. 204-B)");
        layout.addView(etRoom);

        new AlertDialog.Builder(getContext())
                .setTitle("Approve Student")
                .setMessage("Student ID: " + student.get("student_id"))
                .setView(layout)
                .setPositiveButton("Approve", (dialog, which) -> {
                    approveStudent(student, etHall.getText().toString(), etRoom.getText().toString());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void approveStudent(Map<String, Object> student, String hall, String room) {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "approved");
        data.put("hall_name", hall);
        data.put("room_no", room);
        data.put("due_amount", 100); // Initial 100 TK due on approval
        data.put("last_due_update", new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date()));

        // Ultimate ID extraction: handling scientific notation and decimals
        String idValue = "";
        String fieldName = "student_id";
        
        if (student.containsKey("id") && student.get("id") != null) {
            fieldName = "id";
            Object idObj = student.get("id");
            if (idObj instanceof Double) {
                idValue = String.valueOf(((Double) idObj).longValue());
            } else {
                idValue = idObj.toString();
            }
        } else if (student.containsKey("student_id") && student.get("student_id") != null) {
            Object sidObj = student.get("student_id");
            if (sidObj instanceof Double) {
                idValue = String.valueOf(((Double) sidObj).longValue());
            } else {
                idValue = sidObj.toString();
            }
        }

        if (idValue.isEmpty()) {
            Toast.makeText(getContext(), "Error: Student ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        final String finalIdValue = idValue.trim();
        final String finalFieldName = fieldName;
        
        // Use a more direct identifier building
        String identifier = finalFieldName + "=eq." + finalIdValue;
        String jsonPayload = new Gson().toJson(data);

        SupabaseManager.getInstance().updateData("students", identifier, jsonPayload, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Network Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String responseBody = response.body() != null ? response.body().string() : "";
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (response.isSuccessful()) {
                            // If representation returns something, it worked
                            if (!responseBody.trim().equals("[]") && !responseBody.isEmpty()) {
                                Toast.makeText(getContext(), "Student Approved Successfully!", Toast.LENGTH_SHORT).show();
                                fetchAllStudents();
                            } else {
                                // Try fallback with student_id if id failed, or try with quotes
                                if (finalFieldName.equals("id")) {
                                    Object sidObj = student.get("student_id");
                                    String sidValue = (sidObj instanceof Double) ? String.valueOf(((Double) sidObj).longValue()) : sidObj.toString();
                                    tryApproveWithStudentId(sidValue.trim(), data);
                                } else {
                                    tryWithQuotedId(finalFieldName, finalIdValue, data);
                                }
                            }
                        } else {
                            // This part is crucial: if RLS is on, PATCH might return 401 or 404
                            Toast.makeText(getContext(), "Server Error " + response.code() + ": Check RLS Policies", Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        });
    }

    private void tryApproveWithStudentId(String sid, Map<String, Object> data) {
        String identifier = "student_id=eq." + sid;
        SupabaseManager.getInstance().updateData("students", identifier, new Gson().toJson(data), new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {}
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String responseBody = response.body() != null ? response.body().string() : "";
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (response.isSuccessful() && !responseBody.trim().equals("[]")) {
                            Toast.makeText(getContext(), "Student Approved Successfully!", Toast.LENGTH_SHORT).show();
                            fetchAllStudents();
                        } else {
                            // Try with quotes if direct match fails
                            tryWithQuotedId("student_id", sid, data);
                        }
                    });
                }
            }
        });
    }

    private void tryWithQuotedId(String field, String val, Map<String, Object> data) {
        // Some Supabase setups require quotes for text-based ID comparisons in URLs
        String identifier = field + "=eq.%22" + val + "%22"; 
        SupabaseManager.getInstance().updateData("students", identifier, new Gson().toJson(data), new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {}
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String responseBody = response.body() != null ? response.body().string() : "";
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (response.isSuccessful() && !responseBody.trim().equals("[]")) {
                            Toast.makeText(getContext(), "Student Approved Successfully!", Toast.LENGTH_SHORT).show();
                            fetchAllStudents();
                        } else {
                            Toast.makeText(getContext(), "Update Failed: No match found for " + field + " " + val, Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        });
    }
}
