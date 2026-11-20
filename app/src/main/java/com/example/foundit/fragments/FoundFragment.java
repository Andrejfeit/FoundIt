package com.example.foundit.fragments;

import com.example.foundit.R;
import com.example.foundit.models.FakeData;
import com.example.foundit.models.Item;

import java.util.List;

/** Found tab: only items reported as found. */
public class FoundFragment extends BaseItemListFragment {

    @Override
    protected int getTitleRes() {
        return R.string.title_found;
    }

    @Override
    protected List<Item> loadItems() {
        return FakeData.getItemsByType(Item.Type.FOUND);
    }
}
