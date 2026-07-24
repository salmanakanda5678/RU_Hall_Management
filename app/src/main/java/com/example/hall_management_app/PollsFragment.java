package com.example.hall_management_app;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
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

public class PollsFragment extends Fragment implements PollAdapter.OnVoteListener, PollAdapter.OnDeleteListener {

    private RecyclerView rvPolls;
    private PollAdapter adapter;
    private List<Poll> pollList = new ArrayList<>();
    private boolean isAdmin = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_polls, container, false);

        if (getContext() != null) {
            SharedPreferences sp = getContext().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
            isAdmin = sp.getBoolean("is_admin", false);
        }

        rvPolls = view.findViewById(R.id.rvPolls);
        rvPolls.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PollAdapter(pollList, this, isAdmin ? this : null);
        rvPolls.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fabAddPoll);
        if (isAdmin) {
            fab.setVisibility(View.VISIBLE);
            fab.setOnClickListener(v -> showCreatePollDialog());
        }

        fetchPolls();
        return view;
    }

    @Override
    public void onDelete(Poll poll) {
        if (!isAdmin) return;

        new AlertDialog.Builder(getContext())
                .setTitle("Delete Poll")
                .setMessage("Are you sure you want to delete this poll?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    SupabaseManager.getInstance().deleteData("polls", "id=eq." + poll.getId(), new Callback() {
                        @Override
                        public void onFailure(Call call, IOException e) {
                            getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Delete Failed", Toast.LENGTH_SHORT).show());
                        }

                        @Override
                        public void onResponse(Call call, Response response) throws IOException {
                            if (getActivity() != null && response.isSuccessful()) {
                                getActivity().runOnUiThread(() -> {
                                    Toast.makeText(getContext(), "Poll Deleted", Toast.LENGTH_SHORT).show();
                                    fetchPolls();
                                });
                            }
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void fetchPolls() {
        SupabaseManager.getInstance().fetchData("polls?order=created_at.desc", new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Failed to load polls", Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    String json = response.body().string();
                    try {
                        List<Poll> fetched = new Gson().fromJson(json, new TypeToken<List<Poll>>(){}.getType());
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                pollList.clear();
                                pollList.addAll(fetched);
                                adapter.notifyDataSetChanged();
                            });
                        }
                    } catch (Exception e) {
                        android.util.Log.e("PollsFragment", "Parsing error: " + e.getMessage());
                        android.util.Log.e("PollsFragment", "Raw JSON: " + json);
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Data Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                        }
                    }
                }
            }
        });
    }

    private void showCreatePollDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_poll, null);
        EditText etQuestion = dialogView.findViewById(R.id.etPollQuestion);
        LinearLayout llOptions = dialogView.findViewById(R.id.llPollOptionsContainer);
        View btnAddOption = dialogView.findViewById(R.id.btnAddOption);

        btnAddOption.setOnClickListener(v -> {
            EditText et = new EditText(getContext());
            et.setHint("Option " + (llOptions.getChildCount() + 1));
            llOptions.addView(et);
        });

        new AlertDialog.Builder(getContext())
                .setTitle("Create New Poll")
                .setView(dialogView)
                .setPositiveButton("Create", (dialog, which) -> {
                    String question = etQuestion.getText().toString();
                    List<String> options = new ArrayList<>();
                    List<Integer> initialVotes = new ArrayList<>();
                    
                    for (int i = 0; i < llOptions.getChildCount(); i++) {
                        View child = llOptions.getChildAt(i);
                        if (child instanceof EditText) {
                            String opt = ((EditText) child).getText().toString();
                            if (!opt.isEmpty()) {
                                options.add(opt);
                                initialVotes.add(0);
                            }
                        }
                    }

                    if (question.isEmpty() || options.size() < 2) {
                        Toast.makeText(getContext(), "Add question and at least 2 options", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    createPoll(question, options, initialVotes);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void createPoll(String question, List<String> options, List<Integer> initialVotes) {
        Map<String, Object> data = new HashMap<>();
        data.put("question", question);
        data.put("options", options);
        data.put("votes", initialVotes); // Correctly initialized as [0, 0, ...]

        SupabaseManager.getInstance().insertData("polls", new Gson().toJson(data), new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Network Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String body = response.body() != null ? response.body().string() : "";
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (response.isSuccessful()) {
                            Toast.makeText(getContext(), "Poll Created Successfully!", Toast.LENGTH_SHORT).show();
                            fetchPolls();
                        } else {
                            // Clear error reporting to user
                            Toast.makeText(getContext(), "Create Failed (" + response.code() + "): " + body, Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        });
    }

    @Override
    public void onVote(Poll poll, int optionIndex) {
        SharedPreferences sp = getContext().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String currentStudentId = sp.getString("student_id", "");

        if (currentStudentId.isEmpty()) {
            Toast.makeText(getContext(), "Please login to vote", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> voters = poll.getVoters();
        if (voters.contains(currentStudentId)) {
            Toast.makeText(getContext(), "You have already voted in this poll!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Add current user to voters list
        voters.add(currentStudentId);

        List<Integer> currentVotes = new ArrayList<>(poll.getVotes());
        currentVotes.set(optionIndex, currentVotes.get(optionIndex) + 1);

        Map<String, Object> data = new HashMap<>();
        data.put("votes", currentVotes);
        data.put("voters", voters);

        SupabaseManager.getInstance().updateData("polls", "id=eq." + poll.getId(), new Gson().toJson(data), new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Vote Failed", Toast.LENGTH_SHORT).show());
                }
            }
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (getActivity() != null && response.isSuccessful()) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Vote Counted!", Toast.LENGTH_SHORT).show();
                        fetchPolls();
                    });
                }
            }
        });
    }
}
