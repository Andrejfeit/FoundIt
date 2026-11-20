package com.example.foundit.utils;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Adds padding for the status bar, navigation bar and keyboard (the app runs edge-to-edge).
 */
public final class InsetsHelper {

    private InsetsHelper() {
    }

    /**
     * @param includeBottom false when a child view (e.g. BottomNavigationView) already
     *                      handles the bottom inset itself.
     */
    public static void applySystemBarPadding(View root, boolean includeBottom) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, includeBottom ? bars.bottom : 0);
            return insets;
        });
    }
}
