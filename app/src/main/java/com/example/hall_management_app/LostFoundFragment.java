package com.example.hall_management_app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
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

public class LostFoundFragment extends Fragment {

    private RecyclerView rvLostFound;
    private LostFoundAdapter adapter;
    private List<LostFoundItem> itemList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lost_found, container, false);

        rvLostFound = view.findViewById(R.id.rvLostFound);
        rvLostFound.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new LostFoundAdapter(itemList);
        rvLostFound.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fabAddLostFound);
        fab.setOnClickListener(v -> showAddItemDialog());

        fetchItems();

        return view;
    }

    private void fetchItems() {
        SupabaseManager.getInstance().fetchData("lost_found?order=created_at.desc", new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {}

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    String json = response.body().string();
                    List<LostFoundItem> fetched = new Gson().fromJson(json, new TypeToken<List<LostFoundItem>>(){}.getType());
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            itemList.clear();
                            itemList.addAll(fetched);
                            adapter.notifyDataSetChanged();
                        });
                    }
                }
            }
        });
    }

    private void showAddItemDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_lost_found, null);
        EditText etTitle = dialogView.findViewById(R.id.etItemTitle);
        EditText etDesc = dialogView.findViewById(R.id.etItemDesc);
        EditText etContact = dialogView.findViewById(R.id.etItemContact);
        RadioGroup rgType = dialogView.findViewById(R.id.rgItemType);

        new AlertDialog.Builder(getContext())
                .setTitle("Post Lost/Found Item")
                .setView(dialogView)
                .setPositiveButton("Post", (dialog, which) -> {
                    String title = etTitle.getText().toString();
                    String desc = etDesc.getText().toString();
                    String contact = etContact.getText().toString();
                    int selectedId = rgType.getCheckedRadioButtonId();
                    String type = (selectedId == R.id.rbFound) ? "Found" : "Lost";

                    if (title.isEmpty() || desc.isEmpty() || contact.isEmpty()) {
                        Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    postItem(title, desc, contact, type);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void postItem(String title, String desc, String contact, String type) {
        Map<String, String> data = new HashMap<>();
        data.put("title", title);
        data.put("description", desc);
        data.put("contact", contact);
        data.put("type", type);

        String json = new Gson().toJson(data);
        SupabaseManager.getInstance().insertData("lost_found", json, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Post Failed", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (response.isSuccessful()) {
                            Toast.makeText(getContext(), "Posted Successfully", Toast.LENGTH_SHORT).show();
                            fetchItems();
                        } else {
                            Toast.makeText(getContext(), "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        });
    }
}
