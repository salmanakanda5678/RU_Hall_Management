package com.example.hall_management_app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.ViewHolder> {

    private final List<Notice> noticeList;

    public NoticeAdapter(List<Notice> noticeList) {
        this.noticeList = noticeList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notice, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Notice notice = noticeList.get(position);
        holder.title.setText(notice.getTitle());
        holder.desc.setText(notice.getDescription());
        
        // Simple logic to change tag based on content
        if (notice.getTitle().toLowerCase().contains("fee")) {
            holder.tag.setText("৳");
            holder.tag.setBackgroundResource(R.color.amber_bg);
            holder.tag.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.amber));
        } else if (notice.getTitle().toLowerCase().contains("maintenance") || notice.getTitle().toLowerCase().contains("close")) {
            holder.tag.setText("!");
            holder.tag.setBackgroundResource(R.color.red_bg);
            holder.tag.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.red));
        } else {
            holder.tag.setText("i");
            holder.tag.setBackgroundResource(R.color.green_bg);
            holder.tag.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.green));
        }
    }

    @Override
    public int getItemCount() {
        return noticeList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tag, title, desc;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tag = itemView.findViewById(R.id.noticeTag);
            title = itemView.findViewById(R.id.noticeTitle);
            desc = itemView.findViewById(R.id.noticeDesc);
        }
    }
}
