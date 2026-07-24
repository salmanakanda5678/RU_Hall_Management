package com.example.hall_management_app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PollAdapter extends RecyclerView.Adapter<PollAdapter.ViewHolder> {

    private List<Poll> list;
    private OnVoteListener listener;
    private OnDeleteListener deleteListener;

    public interface OnVoteListener {
        void onVote(Poll poll, int optionIndex);
    }

    public interface OnDeleteListener {
        void onDelete(Poll poll);
    }

    public PollAdapter(List<Poll> list, OnVoteListener listener, OnDeleteListener deleteListener) {
        this.list = list;
        this.listener = listener;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_poll, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Poll poll = list.get(position);
        holder.question.setText(poll.getQuestion());
        holder.optionsLayout.removeAllViews();

        List<String> options = poll.getOptions();
        List<Integer> votes = poll.getVotes();
        int totalVotes = 0;
        if (votes != null) {
            for (int v : votes) totalVotes += v;
        }
        holder.totalVotes.setText("Total " + totalVotes + " votes");

        for (int i = 0; i < options.size(); i++) {
            final int index = i;
            Button btn = new Button(holder.itemView.getContext());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 8, 0, 8);
            btn.setLayoutParams(params);
            
            int voteCount = (votes != null && votes.size() > i) ? votes.get(i) : 0;
            btn.setText(options.get(i) + " (" + voteCount + ")");
            btn.setAllCaps(false);
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), R.color.line)));
            btn.setTextColor(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), R.color.ink));

            btn.setOnClickListener(v -> listener.onVote(poll, index));
            holder.optionsLayout.addView(btn);
        }

        holder.itemView.setOnLongClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(poll);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView question, totalVotes;
        LinearLayout optionsLayout;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            question = itemView.findViewById(R.id.tvPollQuestion);
            totalVotes = itemView.findViewById(R.id.tvTotalVotes);
            optionsLayout = itemView.findViewById(R.id.llPollOptions);
        }
    }
}
