package com.example.hall_management_app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ComplaintAdapter extends RecyclerView.Adapter<ComplaintAdapter.ViewHolder> {

    private final List<Complaint> complaintList;
    private OnComplaintClickListener listener;

    public interface OnComplaintClickListener {
        void onComplaintClick(Complaint complaint);
    }

    public ComplaintAdapter(List<Complaint> complaintList) {
        this.complaintList = complaintList;
    }

    public void setOnComplaintClickListener(OnComplaintClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_complaint, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Complaint complaint = complaintList.get(position);
        holder.category.setText(complaint.getCategory());
        holder.desc.setText(complaint.getDescription());
        holder.status.setText(complaint.getStatus().toUpperCase());
        
        if (complaint.getStatus().equalsIgnoreCase("resolved")) {
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.green));
            holder.status.setBackgroundResource(R.color.green_bg);
        } else if (complaint.getStatus().equalsIgnoreCase("accepted")) {
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.navy));
            holder.status.setBackgroundResource(R.color.line);
        } else {
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.amber));
            holder.status.setBackgroundResource(R.color.amber_bg);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onComplaintClick(complaint);
            }
        });
    }

    @Override
    public int getItemCount() {
        return complaintList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView category, desc, status;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            category = itemView.findViewById(R.id.complaintCategory);
            desc = itemView.findViewById(R.id.complaintDesc);
            status = itemView.findViewById(R.id.complaintStatus);
        }
    }
}
