package com.example.foundit;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.models.FakeData;
import com.example.foundit.models.Item;
import com.example.foundit.utils.InsetsHelper;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Form for reporting a new lost or found item. Saves into FakeData (in memory).
 */
public class AddItemActivity extends AppCompatActivity {

    private TextInputLayout nameLayout;
    private TextInputLayout locationLayout;
    private TextInputEditText nameInput;
    private TextInputEditText descriptionInput;
    private TextInputEditText locationInput;
    private Spinner categorySpinner;
    private RadioGroup typeGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_item);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.add_item_root), true);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        nameLayout = findViewById(R.id.add_name_layout);
        locationLayout = findViewById(R.id.add_location_layout);
        nameInput = findViewById(R.id.add_name);
        descriptionInput = findViewById(R.id.add_description);
        locationInput = findViewById(R.id.add_location);
        categorySpinner = findViewById(R.id.add_category);
        typeGroup = findViewById(R.id.add_type_group);

        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                this, R.array.categories, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);

        Button saveButton = findViewById(R.id.btn_save_item);
        saveButton.setOnClickListener(v -> saveItem());
    }

    private void saveItem() {
        nameLayout.setError(null);
        locationLayout.setError(null);

        String name = textOf(nameInput);
        String description = textOf(descriptionInput);
        String location = textOf(locationInput);
        String category = categorySpinner.getSelectedItem().toString();
        int checkedTypeId = typeGroup.getCheckedRadioButtonId();

        if (TextUtils.isEmpty(name)) {
            nameLayout.setError(getString(R.string.error_item_name_required));
            Toast.makeText(this, R.string.error_item_name_required, Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(location)) {
            locationLayout.setError(getString(R.string.error_location_required));
            Toast.makeText(this, R.string.error_location_required, Toast.LENGTH_SHORT).show();
            return;
        }

        Item.Type type;
        if (checkedTypeId == R.id.radio_lost) {
            type = Item.Type.LOST;
        } else if (checkedTypeId == R.id.radio_found) {
            type = Item.Type.FOUND;
        } else {
            Toast.makeText(this, R.string.error_type_required, Toast.LENGTH_SHORT).show();
            return;
        }

        String today = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date());
        FakeData.addItem(name, description, category, today, location, type);

        Toast.makeText(this, R.string.toast_item_added, Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private static String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
