package com.example.foundit.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foundit.DetailsActivity;
import com.example.foundit.R;
import com.example.foundit.adapters.ItemAdapter;
import com.example.foundit.db.ItemRepository;
import com.example.foundit.models.Item;

import java.util.List;

/**
 * Shared code for the Home, Lost and Found tabs: a title and a RecyclerView of items.
 * Subclasses only decide the title and which items to load from the database.
 */
public abstract class BaseItemListFragment extends Fragment {

    private ItemAdapter adapter;
    private TextView emptyView;
    private ItemRepository repository;

    @StringRes
    protected abstract int getTitleRes();

    protected abstract List<Item> loadItems();

    /** Called after the view is inflated, e.g. to set up the filter bar. */
    protected void onViewReady(@NonNull View view) {
    }

    protected ItemRepository getRepository() {
        return repository;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_item_list, container, false);
        repository = new ItemRepository(requireContext());

        TextView title = view.findViewById(R.id.list_title);
        title.setText(getTitleRes());
        emptyView = view.findViewById(R.id.empty_view);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ItemAdapter(this::openDetails);
        recyclerView.setAdapter(adapter);

        onViewReady(view);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Reload every time so added, edited or deleted items show up right away.
        refresh();
    }

    protected void refresh() {
        if (adapter == null) {
            return;
        }
        List<Item> items = loadItems();
        adapter.setItems(items);
        emptyView.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openDetails(Item item) {
        Intent intent = new Intent(requireContext(), DetailsActivity.class);
        intent.putExtra(DetailsActivity.EXTRA_ITEM_ID, item.getId());
        startActivity(intent);
    }
}
