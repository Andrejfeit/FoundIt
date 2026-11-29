package com.example.foundit.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.foundit.AddItemActivity;
import com.example.foundit.R;
import com.example.foundit.models.Item;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Home tab: all reported items, newest first, with search by name and category/date filters. */
public class HomeFragment extends BaseItemListFragment {

    private static final String STATE_DATE = "filter_date";

    private String searchText = "";
    /** Null means "All categories". */
    @Nullable
    private String category;
    /** Null means "Any date"; otherwise "dd.MM.yyyy". */
    @Nullable
    private String date;

    private Button dateButton;
    private Button clearDateButton;

    @Override
    protected int getTitleRes() {
        return R.string.title_home;
    }

    @Override
    protected List<Item> loadItems() {
        return getRepository().search(searchText, category, date);
    }

    @Override
    protected void onViewReady(@NonNull View view) {
        view.findViewById(R.id.filter_bar).setVisibility(View.VISIBLE);

        EditText searchInput = view.findViewById(R.id.search_input);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                searchText = s.toString().trim();
                refresh();
            }
        });

        // "All categories" + the same categories as in the add form.
        List<String> categories = new ArrayList<>();
        categories.add(getString(R.string.filter_all_categories));
        categories.addAll(Arrays.asList(getResources().getStringArray(R.array.categories)));
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        Spinner categorySpinner = view.findViewById(R.id.filter_category);
        categorySpinner.setAdapter(categoryAdapter);
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                category = position == 0 ? null : categories.get(position);
                refresh();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                category = null;
                refresh();
            }
        });

        dateButton = view.findViewById(R.id.filter_date);
        clearDateButton = view.findViewById(R.id.filter_clear_date);
        dateButton.setOnClickListener(v -> pickDate());
        clearDateButton.setOnClickListener(v -> setDate(null));
        updateDateButtons();
    }

    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        if (savedInstanceState != null) {
            date = savedInstanceState.getString(STATE_DATE);
            updateDateButtons();
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_DATE, date);
    }

    private void pickDate() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, day);
            setDate(new SimpleDateFormat(AddItemActivity.DATE_FORMAT, Locale.getDefault())
                    .format(chosen.getTime()));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void setDate(@Nullable String newDate) {
        date = newDate;
        updateDateButtons();
        refresh();
    }

    private void updateDateButtons() {
        if (dateButton == null) {
            return;
        }
        if (date == null) {
            dateButton.setText(R.string.filter_any_date);
        } else {
            dateButton.setText(date);
        }
        clearDateButton.setVisibility(date == null ? View.GONE : View.VISIBLE);
    }
}
