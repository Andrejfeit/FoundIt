package com.example.foundit.fragments;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foundit.DetailsActivity;
import com.example.foundit.R;
import com.example.foundit.adapters.ItemAdapter;
import com.example.foundit.adapters.LocationAdapter;
import com.example.foundit.db.ItemRepository;
import com.example.foundit.models.Item;
import com.example.foundit.utils.MapUtils;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.FolderOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.infowindow.InfoWindow;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Locations tab: an osmdroid map with a marker for every item that has coordinates
 * (red = lost, green = found, grey = resolved or returned), and below it the items grouped
 * by location. Tapping a marker shows a pop-up that opens the item; tapping a location card
 * moves the map to it. Uses osmdroid + Esri tiles instead of Google Maps (no API key needed).
 */
public class LocationsFragment extends Fragment {

    private static final double DEFAULT_ZOOM = 13.0;
    private static final double LOCATION_ZOOM = 16.0;
    /**
     * Items saved at exactly the same point (e.g. two items at City Mall) are spread out by
     * this many degrees (~25 m) so every marker can be tapped.
     */
    private static final double SAME_POINT_OFFSET = 0.0003;

    private static final String STATE_LAT = "map_lat";
    private static final String STATE_LNG = "map_lng";
    private static final String STATE_ZOOM = "map_zoom";

    private MapView mapView;
    private FolderOverlay markersOverlay;
    @Nullable
    private MyLocationNewOverlay myLocationOverlay;
    private LocationAdapter adapter;
    private TextView emptyView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        MapUtils.configureOsmdroid(requireContext()); // before the MapView is inflated
        View view = inflater.inflate(R.layout.fragment_locations, container, false);

        mapView = view.findViewById(R.id.locations_map);
        mapView.setTileSource(MapUtils.createTileSource());
        mapView.setMultiTouchControls(true);
        mapView.setTilesScaledToDpi(true);
        if (savedInstanceState != null && savedInstanceState.containsKey(STATE_LAT)) {
            mapView.getController().setZoom(savedInstanceState.getDouble(STATE_ZOOM));
            mapView.getController().setCenter(new GeoPoint(
                    savedInstanceState.getDouble(STATE_LAT),
                    savedInstanceState.getDouble(STATE_LNG)));
        } else {
            mapView.getController().setZoom(DEFAULT_ZOOM);
            mapView.getController().setCenter(MapUtils.SKOPJE);
        }

        markersOverlay = new FolderOverlay();
        mapView.getOverlays().add(markersOverlay);

        // Blue "you are here" dot, only if the user already allowed location (no prompt here).
        if (hasLocationPermission()) {
            myLocationOverlay = new MyLocationNewOverlay(
                    new GpsMyLocationProvider(requireContext()), mapView);
            mapView.getOverlays().add(myLocationOverlay);
        }

        emptyView = view.findViewById(R.id.empty_view);
        RecyclerView recyclerView = view.findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new LocationAdapter(this::showLocationOnMap);
        recyclerView.setAdapter(adapter);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        mapView.onResume();
        if (myLocationOverlay != null) {
            myLocationOverlay.enableMyLocation();
        }
        // Reload every time so added, edited, resolved or deleted items show up right away.
        ItemRepository repository = new ItemRepository(requireContext());
        Map<String, List<Item>> groups = repository.getItemsGroupedByLocation();
        adapter.setGroups(groups);
        emptyView.setVisibility(groups.isEmpty() ? View.VISIBLE : View.GONE);
        showMarkers(repository.getAll());
    }

    @Override
    public void onPause() {
        if (myLocationOverlay != null) {
            myLocationOverlay.disableMyLocation();
        }
        mapView.onPause();
        super.onPause();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mapView != null) {
            outState.putDouble(STATE_LAT, mapView.getMapCenter().getLatitude());
            outState.putDouble(STATE_LNG, mapView.getMapCenter().getLongitude());
            outState.putDouble(STATE_ZOOM, mapView.getZoomLevelDouble());
        }
    }

    @Override
    public void onDestroyView() {
        InfoWindow.closeAllInfoWindowsOn(mapView);
        mapView.onDetach();
        super.onDestroyView();
    }

    // ---- Markers ----

    private void showMarkers(List<Item> items) {
        InfoWindow.closeAllInfoWindowsOn(mapView);
        markersOverlay.getItems().clear();
        // One shared pop-up, so only one is open at a time.
        ItemInfoWindow infoWindow = new ItemInfoWindow(mapView);
        Map<String, Integer> itemsAtPoint = new HashMap<>();
        for (Item item : items) {
            if (!item.hasCoordinates()) {
                continue; // still listed in the cards below the map
            }
            String key = item.getLatitude() + "," + item.getLongitude();
            Integer seen = itemsAtPoint.get(key);
            int index = seen == null ? 0 : seen;
            itemsAtPoint.put(key, index + 1);

            Marker marker = new Marker(mapView);
            marker.setPosition(new GeoPoint(item.getLatitude(),
                    item.getLongitude() + index * SAME_POINT_OFFSET));
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setIcon(markerIcon(item));
            marker.setTitle(item.getName());
            marker.setSnippet(getString(R.string.map_marker_snippet,
                    getString(item.getType() == Item.Type.LOST
                            ? R.string.type_lost : R.string.type_found),
                    getString(ItemAdapter.statusLabel(item.getStatus())),
                    item.getLocation()));
            marker.setRelatedObject(item);
            marker.setInfoWindow(infoWindow);
            markersOverlay.add(marker);
        }
        mapView.invalidate();
    }

    /** Red for lost, green for found, grey once the item is resolved or returned. */
    private Drawable markerIcon(Item item) {
        @DrawableRes int icon;
        if (!item.isOpen()) {
            icon = R.drawable.ic_marker_resolved;
        } else if (item.getType() == Item.Type.LOST) {
            icon = R.drawable.ic_marker_lost;
        } else {
            icon = R.drawable.ic_marker_found;
        }
        return ContextCompat.getDrawable(requireContext(), icon);
    }

    /** Moves the map to the first item of the tapped location card that has coordinates. */
    private void showLocationOnMap(List<Item> items) {
        for (Item item : items) {
            if (item.hasCoordinates()) {
                mapView.getController().animateTo(
                        new GeoPoint(item.getLatitude(), item.getLongitude()), LOCATION_ZOOM, 500L);
                return;
            }
        }
        Toast.makeText(requireContext(), R.string.toast_location_no_coordinates,
                Toast.LENGTH_SHORT).show();
    }

    private void openDetails(Item item) {
        Intent intent = new Intent(requireContext(), DetailsActivity.class);
        intent.putExtra(DetailsActivity.EXTRA_ITEM_ID, item.getId());
        startActivity(intent);
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    /** Pop-up above a marker: name, "Lost · Open · location" and "Open details". */
    private class ItemInfoWindow extends InfoWindow {

        ItemInfoWindow(MapView mapView) {
            super(R.layout.map_info_window, mapView);
        }

        @Override
        public void onOpen(Object object) {
            Marker marker = (Marker) object;
            Item item = (Item) marker.getRelatedObject();
            ((TextView) mView.findViewById(R.id.info_title)).setText(marker.getTitle());
            ((TextView) mView.findViewById(R.id.info_snippet)).setText(marker.getSnippet());
            mView.setOnTouchListener((v, event) -> {
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    v.performClick();
                    close();
                    openDetails(item);
                }
                return true;
            });
        }

        @Override
        public void onClose() {
        }
    }
}
