package com.example.foundit;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foundit.utils.InsetsHelper;
import com.google.android.material.appbar.MaterialToolbar;

import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.util.MapTileIndex;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;

/**
 * Map (osmdroid, Esri World Street Map tiles) screen for picking a point. Tapping the map places a marker,
 * "Confirm" returns its coordinates in EXTRA_LATITUDE / EXTRA_LONGITUDE.
 * Pass the same extras in to start with a marker already placed.
 */
public class MapPickerActivity extends AppCompatActivity {

    public static final String EXTRA_LATITUDE = "com.example.foundit.EXTRA_LATITUDE";
    public static final String EXTRA_LONGITUDE = "com.example.foundit.EXTRA_LONGITUDE";

    /** Center of Skopje, used when no point is given. */
    private static final GeoPoint SKOPJE = new GeoPoint(42.0, 21.43);
    private static final double DEFAULT_ZOOM = 13.0;
    private static final double POINT_ZOOM = 16.0;

    private static final String STATE_LAT = "lat";
    private static final String STATE_LNG = "lng";

    private MapView mapView;
    private TextView infoView;
    private Button confirmButton;
    @Nullable
    private Marker marker;
    @Nullable
    private GeoPoint picked;

    private static final String ESRI_STREET_MAP_URL =
            "https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/";

    /**
     * osmdroid needs its configuration loaded and the user agent (the app package name) set
     * before any MapView is created. Call this before setContentView() in every map screen.
     */
    @SuppressWarnings("deprecation") // android.preference: avoids an extra androidx dependency
    public static void configureOsmdroid(Context context) {
        Context app = context.getApplicationContext();
        Configuration.getInstance().load(app, PreferenceManager.getDefaultSharedPreferences(app));
        Configuration.getInstance().setUserAgentValue(app.getPackageName());
    }

    /**
     * Esri World Street Map tiles (no API key). Used for every map screen instead of the
     * OSM (403) and Carto (needs a key) servers. Esri URLs are .../tile/{zoom}/{y}/{x}.
     */
    public static OnlineTileSourceBase createTileSource() {
        return new OnlineTileSourceBase("EsriWorldStreetMap", 0, 19, 256, ".jpg",
                new String[]{ESRI_STREET_MAP_URL}, "Tiles © Esri") {
            @Override
            public String getTileURLString(long pMapTileIndex) {
                return getBaseUrl()
                        + MapTileIndex.getZoom(pMapTileIndex) + "/"
                        + MapTileIndex.getY(pMapTileIndex) + "/"   // y before x
                        + MapTileIndex.getX(pMapTileIndex);
            }
        };
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configureOsmdroid(this); // must happen before the MapView is inflated
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_map_picker);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.map_picker_root), true);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        mapView = findViewById(R.id.map);
        infoView = findViewById(R.id.map_picker_info);
        confirmButton = findViewById(R.id.btn_confirm_location);

        mapView.setTileSource(createTileSource());
        mapView.setMultiTouchControls(true);
        mapView.setTilesScaledToDpi(true);

        mapView.getOverlays().add(new MapEventsOverlay(new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                placeMarker(p);
                return true;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                placeMarker(p);
                return true;
            }
        }));

        GeoPoint start = null;
        Bundle source = savedInstanceState != null ? savedInstanceState : getIntent().getExtras();
        String latKey = savedInstanceState != null ? STATE_LAT : EXTRA_LATITUDE;
        String lngKey = savedInstanceState != null ? STATE_LNG : EXTRA_LONGITUDE;
        if (source != null && source.containsKey(latKey) && source.containsKey(lngKey)) {
            start = new GeoPoint(source.getDouble(latKey), source.getDouble(lngKey));
        }

        if (start != null) {
            mapView.getController().setZoom(POINT_ZOOM);
            mapView.getController().setCenter(start);
            placeMarker(start);
        } else {
            mapView.getController().setZoom(DEFAULT_ZOOM);
            mapView.getController().setCenter(SKOPJE);
        }

        confirmButton.setOnClickListener(v -> confirm());
    }

    private void placeMarker(GeoPoint point) {
        picked = point;
        if (marker == null) {
            marker = new Marker(mapView);
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setInfoWindow(null); // a tap on the marker shouldn't open a bubble
            mapView.getOverlays().add(marker);
        }
        marker.setPosition(point);
        mapView.invalidate();
        infoView.setText(getString(R.string.label_coordinates,
                point.getLatitude(), point.getLongitude()));
        confirmButton.setEnabled(true);
    }

    private void confirm() {
        if (picked == null) {
            return;
        }
        Intent result = new Intent();
        result.putExtra(EXTRA_LATITUDE, picked.getLatitude());
        result.putExtra(EXTRA_LONGITUDE, picked.getLongitude());
        setResult(RESULT_OK, result);
        finish();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (picked != null) {
            outState.putDouble(STATE_LAT, picked.getLatitude());
            outState.putDouble(STATE_LNG, picked.getLongitude());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        mapView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        mapView.onDetach();
        super.onDestroy();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
