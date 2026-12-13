package com.example.foundit;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.foundit.fragments.FoundFragment;
import com.example.foundit.fragments.HomeFragment;
import com.example.foundit.fragments.LocationsFragment;
import com.example.foundit.fragments.LostFragment;
import com.example.foundit.utils.InsetsHelper;
import com.example.foundit.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Main screen: Toolbar with an options menu (search and filter, add item, profile, switch
 * between lost / found / map, logout) and a BottomNavigationView that swaps fragments inside
 * the FrameLayout container.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    /** Set by the toolbar "Search" item so the new HomeFragment focuses its search box. */
    private boolean focusSearchOnHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        // BottomNavigationView pads itself for the navigation bar, so skip the bottom inset here.
        InsetsHelper.applySystemBarPadding(findViewById(R.id.main), false);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        bottomNavigation = findViewById(R.id.bottom_navigation);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment fragment;
            if (id == R.id.nav_home) {
                fragment = HomeFragment.newInstance(focusSearchOnHome);
                focusSearchOnHome = false;
            } else if (id == R.id.nav_lost) {
                fragment = new LostFragment();
            } else if (id == R.id.nav_found) {
                fragment = new FoundFragment();
            } else if (id == R.id.nav_locations) {
                fragment = new LocationsFragment();
            } else {
                return false;
            }
            showFragment(fragment);
            return true;
        });

        // On rotation the FragmentManager restores the current fragment by itself.
        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
    }

    private void showFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add_item) {
            startActivity(new Intent(this, AddItemActivity.class));
            return true;
        } else if (id == R.id.action_search) {
            openSearch();
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (id == R.id.action_show_lost) {
            bottomNavigation.setSelectedItemId(R.id.nav_lost);
            return true;
        } else if (id == R.id.action_show_found) {
            bottomNavigation.setSelectedItemId(R.id.nav_found);
            return true;
        } else if (id == R.id.action_show_map) {
            bottomNavigation.setSelectedItemId(R.id.nav_locations);
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** Search and the category/status/date filters live on the Home tab. */
    private void openSearch() {
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
        if (current instanceof HomeFragment) {
            ((HomeFragment) current).focusSearch();
        } else {
            focusSearchOnHome = true;
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
    }

    private void logout() {
        SessionManager.logout(this);
        Toast.makeText(this, R.string.toast_logged_out, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
