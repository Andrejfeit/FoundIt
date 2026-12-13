package com.example.foundit.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.InputMethodManager;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.foundit.AddItemActivity;
import com.example.foundit.R;
import com.example.foundit.db.ItemRepository;
import com.example.foundit.models.Item;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Home tab: all reported items, newest first, with search by name and
 * category / status (open or resolved) / date filters.
 */
public class HomeFragment extends BaseItemListFragment {

    private static final String STATE_DATE = "filter_date";
    private static final String ARG_FOCUS_SEARCH = "focus_search";

    /** @param focusSearch true to put the cursor in the search box when the tab opens */
    public static HomeFragment newInstance(boolean focusSearch) {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_FOCUS_SEARCH, focusSearch);
        fragment.setArguments(args);
        return fragment;
    }

    private String searchText = "";
    /** Null means "All categories". */
    @Nullable
    private String category;
    private ItemRepository.StatusFilter statusFilter = ItemRepository.StatusFilter.ALL;
    /** Null means "Any date"; otherwise "dd.MM.yyyy". */
    @Nullable
    private String date;

    private Button dateButton;
    private Button clearDateButton;
    private EditText searchInput;

    @Override
    protected int getTitleRes() {
        return R.string.title_home;
    }

    @Override
    protected List<Item> loadItems() {
        return getRepository().search(searchText, category, date, statusFilter);
    }

    @Override
    protected void onViewReady(@NonNull View view) {
        view.findViewById(R.id.filter_bar).setVisibility(View.VISIBLE);

        searchInput = view.findViewById(R.id.search_input);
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

        // Same order as ItemRepository.StatusFilter: ALL, OPEN, RESOLVED.
        String[] statuses = {getString(R.string.filter_any_status),
                getString(R.string.filter_open), getString(R.string.filter_resolved)};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        Spinner statusSpinner = view.findViewById(R.id.filter_status);
        statusSpinner.setAdapter(statusAdapter);
        statusSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                statusFilter = ItemRepository.StatusFilter.values()[position];
                refresh();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                statusFilter = ItemRepository.StatusFilter.ALL;
                refresh();
            }
        });

        dateButton = view.findViewById(R.id.filter_date);
        clearDateButton = view.findViewById(R.id.filter_clear_date);
        dateButton.setOnClickListener(v -> pickDate());
        clearDateButton.setOnClickListener(v -> setDate(null));
        updateDateButtons();

        if (getArguments() != null && getArguments().getBoolean(ARG_FOCUS_SEARCH)) {
            getArguments().putBoolean(ARG_FOCUS_SEARCH, false); // only the first time
            searchInput.post(this::focusSearch);
        }
    }

    /** Toolbar "Search": puts the cursor in the search box and opens the keyboard. */
    public void focusSearch() {
        if (searchInput == null) {
            return;
        }
        searchInput.requestFocus();
        InputMethodManager imm = ContextCompat.getSystemService(requireContext(),
                InputMethodManager.class);
        if (imm != null) {
            imm.showSoftInput(searchInput, InputMethodManager.SHOW_IMPLICIT);
        }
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
