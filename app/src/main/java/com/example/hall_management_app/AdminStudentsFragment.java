package com.example.hall_management_app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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

public class AdminStudentsFragment extends Fragment {

    private RecyclerView rvStudents;
    private AdminStudentAdapter adapter;
    private List<Map<String, Object>> studentList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_students, container, false);

        rvStudents = view.findViewById(R.id.rvAdminStudents);
        rvStudents.setLayoutManager(new LinearLayoutManager(getContext()));
        
        adapter = new AdminStudentAdapter(studentList, student -> showUpdateDueDialog(student));
        rvStudents.setAdapter(adapter);

        fetchAllStudents();

        return view;
    }

    private void fetchAllStudents() {
        // Fetch only approved students for due management
        String query = "status=eq.approved&order=full_name.asc";
        SupabaseManager.getInstance().queryData("students", query, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    String json = response.body().string();
                    List<Map<String, Object>> fetched = new Gson().fromJson(json, new TypeToken<List<Map<String, Object>>>(){}.getType());
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            studentList.clear();
                            studentList.addAll(fetched);
                            adapter.notifyDataSetChanged();
                        });
                    }
                }
            }
        });
    }

    private void showUpdateDueDialog(Map<String, Object> student) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Update Due for " + student.get("full_name"));

        final EditText input = new EditText(getContext());
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        Object currentDue = student.get("due_amount");
        input.setText(currentDue != null ? String.valueOf(((Double)currentDue).intValue()) : "0");
        builder.setView(input);

        builder.setPositiveButton("Update", (dialog, which) -> {
            String newDue = input.getText().toString();
            if (!newDue.isEmpty()) {
                updateDue(student, Integer.parseInt(newDue));
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void updateDue(Map<String, Object> student, int newAmount) {
        Map<String, Object> data = new HashMap<>();
        data.put("due_amount", newAmount);
        
        // আইডি এক্সট্রাকশন আরও মজবুত করা হয়েছে
        String sid = "";
        if (student.get("student_id") != null) {
            Object idObj = student.get("student_id");
            if (idObj instanceof Double) {
                sid = String.valueOf(((Double) idObj).longValue());
            } else {
                sid = idObj.toString();
            }
        }

        if (sid.isEmpty()) {
            Toast.makeText(getContext(), "Error: Student ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        String identifier = "student_id=eq." + sid;
        String jsonPayload = new Gson().toJson(data);

        SupabaseManager.getInstance().updateData("students", identifier, jsonPayload, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Network Error", Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (response.isSuccessful()) {
                            Toast.makeText(getContext(), "Due Updated Successfully!", Toast.LENGTH_SHORT).show();
                            fetchAllStudents();
                        } else {
                            // ৪০০ এরর আসলে এখানে চেক করবে কেন হচ্ছে
                            Toast.makeText(getContext(), "Update Failed: " + response.code(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        });
    }

    // Inner Adapter Class
    private static class AdminStudentAdapter extends RecyclerView.Adapter<AdminStudentAdapter.ViewHolder> {
        private List<Map<String, Object>> list;
        private OnStudentClickListener listener;

        interface OnStudentClickListener { void onStudentClick(Map<String, Object> student); }

        AdminStudentAdapter(List<Map<String, Object>> list, OnStudentClickListener listener) {
            this.list = list;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student_admin, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Map<String, Object> s = list.get(position);
            holder.name.setText((String) s.get("full_name"));
            holder.idDept.setText("ID: " + s.get("student_id") + " | " + s.get("department"));
            holder.room.setText("Room: " + (s.get("room_no") != null ? s.get("room_no") : "N/A"));
            
            Object due = s.get("due_amount");
            int dueVal = due != null ? ((Double) due).intValue() : 0;
            holder.due.setText("৳" + dueVal);
            
            holder.itemView.setOnClickListener(v -> listener.onStudentClick(s));
        }

        @Override
        public int getItemCount() { return list.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView name, idDept, room, due;
            ViewHolder(View v) {
                super(v);
                name = v.findViewById(R.id.tvStudentName);
                idDept = v.findViewById(R.id.tvStudentIdDept);
                room = v.findViewById(R.id.tvStudentRoom);
                due = v.findViewById(R.id.tvStudentDue);
            }
        }
    }
}
