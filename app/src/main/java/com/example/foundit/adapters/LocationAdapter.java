package com.example.foundit.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foundit.R;
import com.example.foundit.models.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * One card per location, listing the items reported there and its coordinates.
 * Shown under the map in the Locations tab; tapping a card moves the map there.
 */
public class LocationAdapter extends RecyclerView.Adapter<LocationAdapter.LocationViewHolder> {

    public interface OnLocationClickListener {
        /** @param items the items reported at the tapped location */
        void onLocationClick(List<Item> items);
    }

    private final List<String> locations = new ArrayList<>();
    private final List<List<Item>> itemsPerLocation = new ArrayList<>();
    private final OnLocationClickListener listener;

    public LocationAdapter(OnLocationClickListener listener) {
        this.listener = listener;
    }

    public void setGroups(Map<String, List<Item>> groups) {
        locations.clear();
        itemsPerLocation.clear();
        for (Map.Entry<String, List<Item>> entry : groups.entrySet()) {
            locations.add(entry.getKey());
            itemsPerLocation.add(entry.getValue());
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LocationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.location_row, parent, false);
        return new LocationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LocationViewHolder holder, int position) {
        Context context = holder.itemView.getContext();
        List<Item> items = itemsPerLocation.get(position);

        holder.name.setText(locations.get(position));
        String count = context.getResources().getQuantityString(
                R.plurals.location_item_count, items.size(), items.size());
        Item withCoordinates = null;
        for (Item item : items) {
            if (item.hasCoordinates()) {
                withCoordinates = item;
                break;
            }
        }
        if (withCoordinates != null) {
            count = context.getString(R.string.location_count_with_coordinates, count,
                    withCoordinates.getLatitude(), withCoordinates.getLongitude());
        }
        holder.count.setText(count);

        StringBuilder lines = new StringBuilder();
        for (Item item : items) {
            if (lines.length() > 0) {
                lines.append('\n');
            }
            String typeLabel;
            if (item.getType() == Item.Type.LOST) {
                typeLabel = context.getString(R.string.type_lost);
            } else {
                typeLabel = context.getString(R.string.type_found);
            }
            String label = context.getString(R.string.location_item_type_status, typeLabel,
                    context.getString(ItemAdapter.statusLabel(item.getStatus())));
            lines.append(context.getString(R.string.location_item_line, item.getName(), label));
        }
        holder.items.setText(lines.toString());
        holder.itemView.setOnClickListener(v -> listener.onLocationClick(items));
    }

    @Override
    public int getItemCount() {
        return locations.size();
    }

    static class LocationViewHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView count;
        final TextView items;

        LocationViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.location_name);
            count = itemView.findViewById(R.id.location_count);
            items = itemView.findViewById(R.id.location_items);
        }
    }
}
