package com.example.foundit.fragments;

import com.example.foundit.R;
import com.example.foundit.models.FakeData;
import com.example.foundit.models.Item;

import java.util.List;

/** Home tab: all reported items, newest first. */
public class HomeFragment extends BaseItemListFragment {

    @Override
    protected int getTitleRes() {
        return R.string.title_home;
    }

    @Override
    protected List<Item> loadItems() {
        return FakeData.getAllItems();
    }
}
