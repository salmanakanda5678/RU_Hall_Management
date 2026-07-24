package com.example.hall_management_app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class LostFoundAdapter extends RecyclerView.Adapter<LostFoundAdapter.ViewHolder> {

    private List<LostFoundItem> list;

    public LostFoundAdapter(List<LostFoundItem> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lost_found, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LostFoundItem item = list.get(position);
        holder.title.setText(item.getTitle());
        holder.desc.setText(item.getDescription());
        holder.type.setText(item.getType().toUpperCase());
        holder.contact.setText(item.getContact());
        holder.date.setText(item.getCreatedAt());

        if (item.getType().equalsIgnoreCase("lost")) {
            holder.type.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.red));
            holder.type.setBackgroundTintList(android.content.res.ColorStateList.valueOf(holder.itemView.getContext().getResources().getColor(R.color.red_bg)));
        } else {
            holder.type.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.green));
            holder.type.setBackgroundTintList(android.content.res.ColorStateList.valueOf(holder.itemView.getContext().getResources().getColor(R.color.green_bg)));
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, desc, type, contact, date;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvItemTitle);
            desc = itemView.findViewById(R.id.tvItemDesc);
            type = itemView.findViewById(R.id.tvItemType);
            contact = itemView.findViewById(R.id.tvItemContact);
            date = itemView.findViewById(R.id.tvItemDate);
        }
    }
}
