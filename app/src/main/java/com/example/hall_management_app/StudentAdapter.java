package com.example.hall_management_app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Map;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder> {

    private List<Map<String, Object>> list;
    private OnStudentClickListener listener;

    public interface OnStudentClickListener {
        void onStudentClick(Map<String, Object> student);
    }

    public StudentAdapter(List<Map<String, Object>> list, OnStudentClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_complaint, parent, false); // Reuse layout
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> s = list.get(position);
        holder.title.setText((String) s.get("full_name"));
        holder.desc.setText("ID: " + s.get("student_id") + " | " + s.get("department"));
        
        String currentStatus = (String) s.get("status");
        if (currentStatus == null) currentStatus = "pending";
        
        holder.status.setText(currentStatus.toUpperCase());

        if (currentStatus.equalsIgnoreCase("approved")) {
            holder.status.setTextColor(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), R.color.green));
            holder.status.setBackgroundResource(R.color.green_bg);
        } else {
            holder.status.setTextColor(androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), R.color.amber));
            holder.status.setBackgroundResource(R.color.amber_bg);
        }

        holder.itemView.setOnClickListener(v -> {
            if (!"approved".equalsIgnoreCase((String) s.get("status"))) {
                listener.onStudentClick(s);
            } else {
                android.widget.Toast.makeText(holder.itemView.getContext(), "Already Approved", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, desc, status;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.complaintCategory);
            desc = itemView.findViewById(R.id.complaintDesc);
            status = itemView.findViewById(R.id.complaintStatus);
        }
    }
}
