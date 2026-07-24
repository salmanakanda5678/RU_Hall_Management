package com.example.hall_management_app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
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
import java.util.List;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class DashboardFragment extends Fragment {

    private RecyclerView rvNotices;
    private NoticeAdapter adapter;
    private List<Notice> noticeList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        if (getContext() != null) {
            SharedPreferences sp = getContext().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
            
            TextView tvName = view.findViewById(R.id.tvHeaderNameDashboard);
            TextView tvId = view.findViewById(R.id.tvIdDashboard);
            TextView tvRoom = view.findViewById(R.id.tvRoomDashboard);
            TextView tvHall = view.findViewById(R.id.tvHallNameDashboard);
            TextView tvDept = view.findViewById(R.id.tvDeptDashboard);
            TextView tvSession = view.findViewById(R.id.tvSessionDashboard);
            TextView tvAvatar = view.findViewById(R.id.tvAvatarDashboard);
            ImageView ivAvatar = view.findViewById(R.id.ivAvatarDashboard);

            String fullName = sp.getString("full_name", "Student Name");
            String hallName = sp.getString("hall_name", "Hall Pending");
            
            tvName.setText(fullName);
            tvId.setText(sp.getString("student_id", "000000"));
            tvRoom.setText(sp.getString("room_no", "N/A"));
            tvHall.setText(hallName);
            tvDept.setText(sp.getString("dept", "N/A"));
            tvSession.setText("Session: " + sp.getString("session", "N/A"));
            
            fetchStudentDue(sp.getString("student_id", ""), view.findViewById(R.id.tvFeeDueDashboard));

            // Load saved photo
            String base64Image = sp.getString("profile_image", "");
            if (!base64Image.isEmpty()) {
                try {
                    byte[] decodedString = android.util.Base64.decode(base64Image, android.util.Base64.DEFAULT);
                    android.graphics.Bitmap decodedByte = android.graphics.BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    ivAvatar.setImageBitmap(decodedByte);
                    ivAvatar.setVisibility(View.VISIBLE);
                    tvAvatar.setVisibility(View.GONE);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (fullName != null && fullName.length() >= 2) {
                tvAvatar.setText(fullName.substring(0, 2).toUpperCase());
            }
        }

        rvNotices = view.findViewById(R.id.rvNotices);
        rvNotices.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NoticeAdapter(noticeList);
        rvNotices.setAdapter(adapter);

        fetchNotices();

        return view;
    }

    private void fetchStudentDue(String studentId, TextView tvDue) {
        if (studentId.isEmpty()) return;
        SupabaseManager.getInstance().queryData("students", "student_id=eq." + studentId, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {}

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    String json = response.body().string();
                    List<Map<String, Object>> students = new Gson().fromJson(json, new TypeToken<List<Map<String, Object>>>(){}.getType());
                    if (!students.isEmpty() && getActivity() != null) {
                        Map<String, Object> student = students.get(0);
                        Object due = student.get("due_amount");
                        int dueVal = due != null ? ((Double) due).intValue() : 0;
                        getActivity().runOnUiThread(() -> tvDue.setText("৳" + dueVal));
                    }
                }
            }
        });
    }

    private void fetchNotices() {
        SupabaseManager.getInstance().fetchData("notices?order=created_at.desc", new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Failed to load notices", Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    String json = response.body().string();
                    List<Notice> fetchedNotices = new Gson().fromJson(json, new TypeToken<List<Notice>>(){}.getType());
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            noticeList.clear();
                            noticeList.addAll(fetchedNotices);
                            adapter.notifyDataSetChanged();
                        });
                    }
                }
            }
        });
    }
}
