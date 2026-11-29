package com.example.foundit.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foundit.R;
import com.example.foundit.adapters.LocationAdapter;
import com.example.foundit.db.ItemRepository;
import com.example.foundit.models.Item;

import java.util.List;
import java.util.Map;

/**
 * Locations tab: items from the database grouped by location, with coordinates when known.
 * Text only for now; a Google Map will replace it later.
 */
public class LocationsFragment extends Fragment {

    private LocationAdapter adapter;
    private TextView emptyView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_item_list, container, false);

        TextView title = view.findViewById(R.id.list_title);
        title.setText(R.string.title_locations);
        emptyView = view.findViewById(R.id.empty_view);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new LocationAdapter();
        recyclerView.setAdapter(adapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        Map<String, List<Item>> groups =
                new ItemRepository(requireContext()).getItemsGroupedByLocation();
        adapter.setGroups(groups);
        emptyView.setVisibility(groups.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
