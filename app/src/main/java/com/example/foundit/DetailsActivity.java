package com.example.foundit;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;

import com.example.foundit.adapters.ItemAdapter;
import com.example.foundit.db.ItemRepository;
import com.example.foundit.db.UserRepository;
import com.example.foundit.models.Item;
import com.example.foundit.models.User;
import com.example.foundit.utils.InsetsHelper;
import com.example.foundit.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Shows one item, loaded from the database by the id in EXTRA_ITEM_ID.
 * The item is reloaded in onResume so changes made in the edit screen show up.
 * An OPEN item can be resolved here ("Found it!" for LOST, "This belongs to a lost item" for
 * FOUND), optionally linking it to a matching item of the other type; a RESOLVED item can
 * then be marked as returned.
 */
public class DetailsActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM_ID = "com.example.foundit.EXTRA_ITEM_ID";

    private ItemRepository repository;
    private long itemId;
    private Item item;

    private ImageView photoView;
    private TextView nameView;
    private TextView typeView;
    private TextView statusView;
    private TextView statusLineView;
    private TextView matchedView;
    private TextView categoryView;
    private TextView locationView;
    private TextView coordinatesView;
    private TextView dateView;
    private TextView descriptionView;
    private Button contactButton;
    private Button resolveButton;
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
        statusView = findViewById(R.id.details_status);
        statusLineView = findViewById(R.id.details_status_line);
        matchedView = findViewById(R.id.details_matched);
        matchedView.setPaintFlags(matchedView.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        categoryView = findViewById(R.id.details_category);
        locationView = findViewById(R.id.details_location);
        coordinatesView = findViewById(R.id.details_coordinates);
        dateView = findViewById(R.id.details_date);
        descriptionView = findViewById(R.id.details_description);
        resolveButton = findViewById(R.id.btn_resolve);
        returnedButton = findViewById(R.id.btn_mark_returned);
        ownerActions = findViewById(R.id.details_owner_actions);

        contactButton = findViewById(R.id.btn_contact);
        Button editButton = findViewById(R.id.btn_edit);
        Button deleteButton = findViewById(R.id.btn_delete);

        contactButton.setOnClickListener(v -> showContact());
        resolveButton.setOnClickListener(v -> showResolveDialog());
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

        bindStatus();

        boolean canEdit = canEdit(item);
        ownerActions.setVisibility(canEdit ? View.VISIBLE : View.GONE);
        // No point contacting yourself about your own report.
        boolean own = item.getOwnerUsername() != null
                && item.getOwnerUsername().equals(SessionManager.getUsername(this));
        contactButton.setVisibility(own ? View.GONE : View.VISIBLE);
    }

    private void bindStatus() {
        ItemAdapter.bindStatusBadge(statusView, item.getStatus());

        Item.Status status = item.getStatus();
        if (status == Item.Status.OPEN) {
            statusLineView.setVisibility(View.GONE);
        } else {
            String date = item.getResolvedDate() == null ? "" : item.getResolvedDate();
            int colorRes = status == Item.Status.RETURNED
                    ? R.color.status_returned : R.color.status_resolved;
            int color = ContextCompat.getColor(this, colorRes);
            statusLineView.setText(getString(status == Item.Status.RETURNED
                    ? R.string.label_returned_on : R.string.label_resolved_on, date));
            statusLineView.setTextColor(color);
            TextViewCompat.setCompoundDrawableTintList(statusLineView,
                    ColorStateList.valueOf(color));
            statusLineView.setVisibility(View.VISIBLE);
        }

        // Link to the item this one was matched with (it may have been deleted since).
        Item matched = item.getMatchedItemId() == null
                ? null : repository.getById(item.getMatchedItemId());
        if (matched != null) {
            matchedView.setText(getString(R.string.label_matched_with, matched.getName()));
            matchedView.setOnClickListener(v -> {
                Intent intent = new Intent(this, DetailsActivity.class);
                intent.putExtra(EXTRA_ITEM_ID, matched.getId());
                startActivity(intent);
            });
            matchedView.setVisibility(View.VISIBLE);
        } else {
            matchedView.setOnClickListener(null);
            matchedView.setVisibility(View.GONE);
        }

        // Open items can be resolved by whoever may edit them.
        resolveButton.setText(item.getType() == Item.Type.LOST
                ? R.string.btn_found_it : R.string.btn_belongs_to_lost);
        resolveButton.setVisibility(status == Item.Status.OPEN && canEdit(item)
                ? View.VISIBLE : View.GONE);

        // Resolved items can be marked returned by the reporter of either linked item.
        boolean canReturn = canEdit(item) || (matched != null && canEdit(matched));
        returnedButton.setVisibility(status == Item.Status.RESOLVED && canReturn
                ? View.VISIBLE : View.GONE);
    }

    /** Sample items have no owner, so anyone may edit them; otherwise only the reporter can. */
    private boolean canEdit(Item someItem) {
        String owner = someItem.getOwnerUsername();
        return owner == null || owner.equals(SessionManager.getUsername(this));
    }

    // ---- Resolve ----

    /**
     * Lists the OPEN items of the other type (same category first). The first option resolves
     * the item without a match ("Found it myself" / "The owner didn't report it here").
     */
    private void showResolveDialog() {
        boolean lost = item.getType() == Item.Type.LOST;
        List<Item> candidates = repository.getMatchCandidates(item);
        List<CharSequence> options = new ArrayList<>();
        options.add(getString(lost ? R.string.option_found_it_myself
                : R.string.option_owner_not_listed));
        for (Item candidate : candidates) {
            options.add(getString(R.string.match_option, candidate.getName(),
                    candidate.getCategory(), candidate.getLocation(), candidate.getDate()));
        }
        new AlertDialog.Builder(this)
                .setTitle(lost ? R.string.dialog_found_it_title : R.string.dialog_belongs_title)
                .setItems(options.toArray(new CharSequence[0]), (dialog, which) ->
                        resolve(which == 0 ? null : candidates.get(which - 1)))
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    private void resolve(@Nullable Item match) {
        String today = new SimpleDateFormat(AddItemActivity.DATE_FORMAT, Locale.getDefault())
                .format(new Date());
        Long matchId = match == null ? null : match.getId();
        if (!repository.resolve(item.getId(), matchId, today)) {
            Toast.makeText(this, R.string.toast_resolve_failed, Toast.LENGTH_LONG).show();
            return;
        }
        reload();
        if (match == null) {
            Toast.makeText(this, getString(R.string.toast_item_resolved, item.getName()),
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, getString(R.string.toast_items_matched,
                    item.getName(), match.getName()), Toast.LENGTH_SHORT).show();
        }
    }

    private void reload() {
        Item fresh = repository.getById(itemId);
        if (fresh != null) {
            item = fresh;
            bindItem();
        }
    }

    /**
     * Lists the ways to reach the reporter: call or SMS their phone, email them. The SMS and
     * email open with a message about this item already filled in.
     */
    private void showContact() {
        String owner = item.getOwnerUsername();
        User user = owner == null ? null : new UserRepository(this).getUser(owner);
        String phone = user == null ? null : user.getPhone();
        String email = user == null ? null : user.getEmail();
        if (TextUtils.isEmpty(phone) && TextUtils.isEmpty(email)) {
            Toast.makeText(this, R.string.toast_no_contact, Toast.LENGTH_SHORT).show();
            return;
        }
        String message = getString(item.getType() == Item.Type.LOST
                ? R.string.contact_message_lost : R.string.contact_message_found, item.getName());

        List<CharSequence> labels = new ArrayList<>();
        List<Intent> intents = new ArrayList<>();
        if (!TextUtils.isEmpty(phone)) {
            labels.add(getString(R.string.contact_call, phone));
            intents.add(new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null)));
            Intent sms = new Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", phone, null));
            sms.putExtra("sms_body", message);
            labels.add(getString(R.string.contact_sms, phone));
            intents.add(sms);
        }
        if (!TextUtils.isEmpty(email)) {
            Intent mail = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
            mail.putExtra(Intent.EXTRA_EMAIL, new String[]{email});
            mail.putExtra(Intent.EXTRA_SUBJECT,
                    getString(R.string.contact_email_subject, item.getName()));
            mail.putExtra(Intent.EXTRA_TEXT, message);
            labels.add(getString(R.string.contact_email, email));
            intents.add(mail);
        }
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_contact_title, owner))
                .setItems(labels.toArray(new CharSequence[0]),
                        (d, which) -> startContactApp(intents.get(which)))
                .setNegativeButton(R.string.dialog_close, null)
                .show();
    }

    private void startContactApp(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.toast_no_contact_app, Toast.LENGTH_SHORT).show();
        }
    }

    private void markReturned() {
        if (repository.markReturned(item)) {
            reload();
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
