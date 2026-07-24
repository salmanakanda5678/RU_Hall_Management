package com.example.hall_management_app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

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

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class NoticesFragment extends Fragment {

    private RecyclerView rvNotices;
    private NoticeAdapter adapter;
    private List<Notice> noticeList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notices, container, false);

        rvNotices = view.findViewById(R.id.rvNotices);
        rvNotices.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NoticeAdapter(noticeList);
        rvNotices.setAdapter(adapter);

        fetchNotices();

        return view;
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
