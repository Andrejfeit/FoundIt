package com.example.foundit.utils;

import android.content.Context;
import android.preference.PreferenceManager;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.util.MapTileIndex;

/**
 * Shared osmdroid setup for every map screen (MapPickerActivity, LocationsFragment).
 * osmdroid shows OpenStreetMap-style maps without a Google Maps API key.
 */
public final class MapUtils {

    /** Center of Skopje, used when there is no better point to show. */
    public static final GeoPoint SKOPJE = new GeoPoint(42.0, 21.43);

    private static final String ESRI_STREET_MAP_URL =
            "https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/";

    private MapUtils() {
    }

    /**
     * osmdroid needs its configuration loaded and the user agent (the app package name) set
     * before any MapView is created. Call this before inflating a layout with a MapView.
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
}
