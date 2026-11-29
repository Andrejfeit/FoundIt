package com.example.foundit.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foundit.R;
import com.example.foundit.models.Item;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows lost/found items as cards in a RecyclerView.
 */
public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Item item);
    }

    private final List<Item> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public ItemAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Item> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_row, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        Item item = items.get(position);
        Context context = holder.itemView.getContext();

        holder.name.setText(item.getName());
        holder.meta.setText(context.getString(R.string.item_meta,
                item.getCategory(), item.getLocation()));
        if (item.isReturned()) {
            holder.date.setText(context.getString(R.string.item_returned_suffix, item.getDate()));
        } else {
            holder.date.setText(item.getDate());
        }
        bindTypeBadge(holder.type, item.getType());

        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /** Sets the "Lost"/"Found" text and the red/green background of a badge TextView. */
    public static void bindTypeBadge(TextView badge, Item.Type type) {
        Context context = badge.getContext();
        int textRes;
        int colorRes;
        if (type == Item.Type.LOST) {
            textRes = R.string.type_lost;
            colorRes = R.color.badge_lost;
        } else {
            textRes = R.string.type_found;
            colorRes = R.color.badge_found;
        }
        badge.setText(textRes);
        badge.setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(context, colorRes)));
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView type;
        final TextView meta;
        final TextView date;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.item_name);
            type = itemView.findViewById(R.id.item_type);
            meta = itemView.findViewById(R.id.item_meta);
            date = itemView.findViewById(R.id.item_date);
        }
    }
}
