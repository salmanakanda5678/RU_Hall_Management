package com.example.hall_management_app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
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

public class AdminNoticesFragment extends Fragment {

    private EditText etTitle, etDesc;
    private Button btnPost;
    private RecyclerView rvNotices;
    private NoticeAdapter adapter;
    private List<Notice> noticeList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_notices, container, false);

        initViews(view);
        setupRecyclerView();

        btnPost.setOnClickListener(v -> postNotice());
        fetchNotices();

        return view;
    }

    private void initViews(View v) {
        etTitle = v.findViewById(R.id.etNoticeTitle);
        etDesc = v.findViewById(R.id.etNoticeDesc);
        btnPost = v.findViewById(R.id.btnPostNotice);
        rvNotices = v.findViewById(R.id.rvAdminNotices);
    }

    private void setupRecyclerView() {
        rvNotices.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NoticeAdapter(noticeList);
        rvNotices.setAdapter(adapter);
    }

    private void postNotice() {
        String title = etTitle.getText().toString();
        String desc = etDesc.getText().toString();

        if (title.isEmpty() || desc.isEmpty()) {
            Toast.makeText(getContext(), "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> data = new HashMap<>();
        data.put("title", title);
        data.put("description", desc);

        String json = new Gson().toJson(data);

        SupabaseManager.getInstance().insertData("notices", json, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Failed to post", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (response.isSuccessful()) {
                            Toast.makeText(getContext(), "Notice Posted Successfully!", Toast.LENGTH_SHORT).show();
                            etTitle.setText("");
                            etDesc.setText("");
                            fetchNotices();
                        } else {
                            // This will show if there is a permission (403) or other DB error
                            Toast.makeText(getContext(), "Post Failed: Code " + response.code(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        });
    }

    private void fetchNotices() {
        SupabaseManager.getInstance().fetchData("notices?order=created_at.desc", new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {}

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    String json = response.body().string();
                    List<Notice> fetched = new Gson().fromJson(json, new TypeToken<List<Notice>>(){}.getType());
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            noticeList.clear();
                            noticeList.addAll(fetched);
                            adapter.notifyDataSetChanged();
                        });
                    }
                }
            }
        });
    }
}
