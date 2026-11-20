package com.example.foundit.fragments;

import com.example.foundit.R;
import com.example.foundit.models.FakeData;
import com.example.foundit.models.Item;

import java.util.List;

/** Lost tab: only items reported as lost. */
public class LostFragment extends BaseItemListFragment {

    @Override
    protected int getTitleRes() {
        return R.string.title_lost;
    }

    @Override
    protected List<Item> loadItems() {
        return FakeData.getItemsByType(Item.Type.LOST);
    }
}
