package com.example.foundit;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.adapters.ItemAdapter;
import com.example.foundit.db.ItemRepository;
import com.example.foundit.db.UserRepository;
import com.example.foundit.models.Item;
import com.example.foundit.utils.InsetsHelper;
import com.example.foundit.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;

/**
 * Shows one item, loaded from the database by the id in EXTRA_ITEM_ID.
 * The item is reloaded in onResume so changes made in the edit screen show up.
 */
public class DetailsActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM_ID = "com.example.foundit.EXTRA_ITEM_ID";

    private ItemRepository repository;
    private long itemId;
    private Item item;

    private ImageView photoView;
    private TextView nameView;
    private TextView typeView;
    private TextView returnedView;
    private TextView categoryView;
    private TextView locationView;
    private TextView coordinatesView;
    private TextView dateView;
    private TextView descriptionView;
    private Button returnedButton;
    private View ownerActions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        itemId = getIntent().getLongExtra(EXTRA_ITEM_ID, -1);
        if (itemId == -1) {
            finish();
            return;
        }
        repository = new ItemRepository(this);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_details);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.details_root), true);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        photoView = findViewById(R.id.details_photo);
        nameView = findViewById(R.id.details_name);
        typeView = findViewById(R.id.details_type);
        returnedView = findViewById(R.id.details_returned);
        categoryView = findViewById(R.id.details_category);
        locationView = findViewById(R.id.details_location);
        coordinatesView = findViewById(R.id.details_coordinates);
        dateView = findViewById(R.id.details_date);
        descriptionView = findViewById(R.id.details_description);
        returnedButton = findViewById(R.id.btn_mark_returned);
        ownerActions = findViewById(R.id.details_owner_actions);

        Button contactButton = findViewById(R.id.btn_contact);
        Button editButton = findViewById(R.id.btn_edit);
        Button deleteButton = findViewById(R.id.btn_delete);

        contactButton.setOnClickListener(v -> showContact());
        returnedButton.setOnClickListener(v -> markReturned());
        editButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddItemActivity.class);
            intent.putExtra(AddItemActivity.EXTRA_ITEM_ID, item.getId());
            startActivity(intent);
        });
        deleteButton.setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        item = repository.getById(itemId);
        if (item == null) {
            Toast.makeText(this, R.string.toast_item_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        bindItem();
    }

    private void bindItem() {
        nameView.setText(item.getName());
        ItemAdapter.bindTypeBadge(typeView, item.getType());
        categoryView.setText(item.getCategory());
        locationView.setText(item.getLocation());
        dateView.setText(item.getDate());
        descriptionView.setText(item.getDescription());

        if (item.hasCoordinates()) {
            coordinatesView.setText(getString(R.string.label_coordinates,
                    item.getLatitude(), item.getLongitude()));
            coordinatesView.setVisibility(View.VISIBLE);
        } else {
            coordinatesView.setVisibility(View.GONE);
        }

        boolean hasPhoto = item.getPhoto() != null
                && AddItemActivity.loadPhoto(photoView, item.getPhoto());
        photoView.setVisibility(hasPhoto ? View.VISIBLE : View.GONE);

        returnedView.setVisibility(item.isReturned() ? View.VISIBLE : View.GONE);
        returnedButton.setVisibility(item.isReturned() ? View.GONE : View.VISIBLE);

        // Sample items have no owner, so anyone may edit them; otherwise only the reporter can.
        String owner = item.getOwnerUsername();
        boolean canEdit = owner == null || owner.equals(SessionManager.getUsername(this));
        ownerActions.setVisibility(canEdit ? View.VISIBLE : View.GONE);
    }

    private void showContact() {
        String owner = item.getOwnerUsername();
        String contact = owner == null ? null : new UserRepository(this).getContact(owner);
        if (TextUtils.isEmpty(contact)) {
            Toast.makeText(this, R.string.toast_no_contact, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, getString(R.string.toast_contact_details, owner, contact),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void markReturned() {
        if (repository.markReturned(item.getId())) {
            item.setReturned(true);
            bindItem();
            Toast.makeText(this, getString(R.string.toast_marked_returned, item.getName()),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, item.getName()))
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    if (repository.delete(item.getId())) {
                        Toast.makeText(this, R.string.toast_item_deleted, Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
