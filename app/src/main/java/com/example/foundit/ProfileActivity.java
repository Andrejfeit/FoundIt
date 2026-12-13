package com.example.foundit;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foundit.adapters.ItemAdapter;
import com.example.foundit.db.ItemRepository;
import com.example.foundit.db.UserRepository;
import com.example.foundit.models.Item;
import com.example.foundit.models.User;
import com.example.foundit.utils.InsetsHelper;
import com.example.foundit.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

/**
 * User profile (opened from the toolbar menu): username and contact, counts of the user's
 * lost / found / resolved reports, the list of their own reports, and logout.
 */
public class ProfileActivity extends AppCompatActivity {

    private String username;
    private ItemRepository repository;
    private ItemAdapter adapter;
    private TextView emptyView;
    private View statLost;
    private View statFound;
    private View statResolved;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        username = SessionManager.getUsername(this);
        if (username == null) {
            finish(); // not logged in
            return;
        }
        repository = new ItemRepository(this);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.profile_root), true);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView usernameView = findViewById(R.id.profile_username);
        TextView contactView = findViewById(R.id.profile_contact);
        usernameView.setText(username);
        User user = new UserRepository(this).getUser(username);
        List<String> contacts = new ArrayList<>();
        if (user != null && !TextUtils.isEmpty(user.getPhone())) {
            contacts.add(user.getPhone());
        }
        if (user != null && !TextUtils.isEmpty(user.getEmail())) {
            contacts.add(user.getEmail());
        }
        contactView.setText(contacts.isEmpty() ? getString(R.string.profile_no_contact)
                : TextUtils.join("\n", contacts));

        statLost = findViewById(R.id.stat_lost);
        statFound = findViewById(R.id.stat_found);
        statResolved = findViewById(R.id.stat_resolved);
        emptyView = findViewById(R.id.profile_empty);

        RecyclerView recyclerView = findViewById(R.id.profile_items);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ItemAdapter(item -> {
            Intent intent = new Intent(this, DetailsActivity.class);
            intent.putExtra(DetailsActivity.EXTRA_ITEM_ID, item.getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        findViewById(R.id.btn_profile_logout).setOnClickListener(v -> logout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload so edits, deletes and resolves made from here show up.
        List<Item> items = repository.getByOwner(username);
        adapter.setItems(items);
        emptyView.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        int lost = 0;
        int found = 0;
        int resolved = 0;
        for (Item item : items) {
            if (item.getType() == Item.Type.LOST) {
                lost++;
            } else {
                found++;
            }
            if (!item.isOpen()) {
                resolved++;
            }
        }
        bindStat(statLost, lost, R.string.stat_lost);
        bindStat(statFound, found, R.string.stat_found);
        bindStat(statResolved, resolved, R.string.stat_resolved);
    }

    private static void bindStat(View stat, int value, @StringRes int label) {
        ((TextView) stat.findViewById(R.id.stat_value)).setText(String.valueOf(value));
        ((TextView) stat.findViewById(R.id.stat_label)).setText(label);
    }

    private void logout() {
        SessionManager.logout(this);
        Toast.makeText(this, R.string.toast_logged_out, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
