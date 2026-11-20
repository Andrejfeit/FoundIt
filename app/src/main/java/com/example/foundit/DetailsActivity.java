package com.example.foundit;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.adapters.ItemAdapter;
import com.example.foundit.models.Item;
import com.example.foundit.utils.InsetsHelper;
import com.google.android.material.appbar.MaterialToolbar;

/**
 * Shows one item. The Item is passed in via the EXTRA_ITEM Intent extra.
 */
public class DetailsActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM = "com.example.foundit.EXTRA_ITEM";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Item item = readItem(getIntent());
        if (item == null) {
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_details);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.details_root), true);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView name = findViewById(R.id.details_name);
        TextView type = findViewById(R.id.details_type);
        TextView category = findViewById(R.id.details_category);
        TextView location = findViewById(R.id.details_location);
        TextView date = findViewById(R.id.details_date);
        TextView description = findViewById(R.id.details_description);

        name.setText(item.getName());
        ItemAdapter.bindTypeBadge(type, item.getType());
        category.setText(item.getCategory());
        location.setText(item.getLocation());
        date.setText(item.getDate());
        description.setText(item.getDescription());

        Button contactButton = findViewById(R.id.btn_contact);
        Button returnedButton = findViewById(R.id.btn_mark_returned);

        contactButton.setOnClickListener(v -> Toast.makeText(this,
                getString(R.string.toast_contact, item.getName()), Toast.LENGTH_SHORT).show());
        returnedButton.setOnClickListener(v -> Toast.makeText(this,
                getString(R.string.toast_marked_returned, item.getName()), Toast.LENGTH_SHORT).show());
    }

    @SuppressWarnings("deprecation")
    private static Item readItem(Intent intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return intent.getSerializableExtra(EXTRA_ITEM, Item.class);
        }
        return (Item) intent.getSerializableExtra(EXTRA_ITEM);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
