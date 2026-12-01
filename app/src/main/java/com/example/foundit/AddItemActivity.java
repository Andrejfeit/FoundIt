package com.example.foundit;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.foundit.db.ItemRepository;
import com.example.foundit.models.Item;
import com.example.foundit.utils.InsetsHelper;
import com.example.foundit.utils.SessionManager;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Form for reporting a new lost or found item, or editing an existing one
 * (when EXTRA_ITEM_ID is passed). Saves into the SQLite database.
 */
public class AddItemActivity extends AppCompatActivity {

    /** Optional: id of the item to edit. Without it the form creates a new item. */
    public static final String EXTRA_ITEM_ID = "com.example.foundit.EXTRA_ITEM_ID";

    public static final String DATE_FORMAT = "dd.MM.yyyy";

    private static final String STATE_PHOTO = "photo";
    private static final String STATE_PENDING_CAMERA_PHOTO = "pending_camera_photo";
    private static final String STATE_LAT = "lat";
    private static final String STATE_LNG = "lng";

    /** Typed addresses are searched inside this city. */
    private static final String GEOCODE_CITY_SUFFIX = ", Skopje";

    private TextInputLayout nameLayout;
    private TextInputLayout locationLayout;
    private TextInputEditText nameInput;
    private TextInputEditText descriptionInput;
    private TextInputEditText locationInput;
    private Spinner categorySpinner;
    private RadioGroup typeGroup;
    private TextView coordinatesView;
    private ProgressBar locationProgress;
    private Button locationButton;
    private Button findAddressButton;
    private Button pickOnMapButton;
    private ImageView photoPreview;
    private Button pickPhotoButton;
    private Button takePhotoButton;
    private Button removePhotoButton;

    private ItemRepository repository;
    private FusedLocationProviderClient locationClient;
    private CancellationTokenSource locationCancellation;

    /** The item being edited, or null when adding a new one. */
    @Nullable
    private Item editingItem;
    @Nullable
    private String photoUri;
    /** File the camera app is writing into right now ("Take photo"), until it returns. */
    @Nullable
    private File pendingCameraFile;
    @Nullable
    private Double latitude;
    @Nullable
    private Double longitude;
    /** True while the app itself writes into the location field (not the user typing). */
    private boolean settingLocationText;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    this::onLocationPermissionResult);

    private final ActivityResultLauncher<Intent> mapPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    this::onMapPicked);

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        if (granted) {
                            launchCamera();
                        } else {
                            Toast.makeText(this, R.string.toast_camera_permission_denied,
                                    Toast.LENGTH_LONG).show();
                        }
                    });

    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(),
                    this::onPictureTaken);

    private final ActivityResultLauncher<String[]> pickPhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(),
                    this::onPhotoPicked);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_item);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.add_item_root), true);

        repository = new ItemRepository(this);
        locationClient = LocationServices.getFusedLocationProviderClient(this);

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
        coordinatesView = findViewById(R.id.add_coordinates);
        locationProgress = findViewById(R.id.location_progress);
        locationButton = findViewById(R.id.btn_use_location);
        findAddressButton = findViewById(R.id.btn_find_address);
        pickOnMapButton = findViewById(R.id.btn_pick_on_map);
        photoPreview = findViewById(R.id.add_photo_preview);
        pickPhotoButton = findViewById(R.id.btn_pick_photo);
        removePhotoButton = findViewById(R.id.btn_remove_photo);
        takePhotoButton = findViewById(R.id.btn_take_photo);

        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                this, R.array.categories, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);

        Button saveButton = findViewById(R.id.btn_save_item);
        saveButton.setOnClickListener(v -> saveItem());
        locationButton.setOnClickListener(v -> requestCurrentLocation());
        findAddressButton.setOnClickListener(v -> findAddress());
        pickOnMapButton.setOnClickListener(v -> openMapPicker());
        locationInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                findAddress();
                return true;
            }
            return false;
        });
        pickPhotoButton.setOnClickListener(v -> pickPhotoLauncher.launch(new String[]{"image/*"}));
        takePhotoButton.setOnClickListener(v -> takePhoto());
        removePhotoButton.setOnClickListener(v -> {
            photoUri = null;
            showPhoto();
        });

        long editId = getIntent().getLongExtra(EXTRA_ITEM_ID, -1);
        if (editId != -1) {
            editingItem = repository.getById(editId);
            if (editingItem == null) {
                Toast.makeText(this, R.string.toast_item_not_found, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            toolbar.setTitle(R.string.title_edit_item);
            saveButton.setText(R.string.btn_update_item);
            if (savedInstanceState == null) {
                fillForm(editingItem);
            }
        }

        if (savedInstanceState != null) {
            photoUri = savedInstanceState.getString(STATE_PHOTO);
            String pending = savedInstanceState.getString(STATE_PENDING_CAMERA_PHOTO);
            if (pending != null) {
                pendingCameraFile = new File(pending);
            }
            if (savedInstanceState.containsKey(STATE_LAT)) {
                latitude = savedInstanceState.getDouble(STATE_LAT);
                longitude = savedInstanceState.getDouble(STATE_LNG);
            }
        }
        showCoordinates();
        showPhoto();
    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        // Added here, after the field's text has been filled/restored, so that only the
        // user's own typing counts. Typing a different address makes the saved coordinates
        // stale, so drop them until "Find address" or "Use my current location" is used again.
        locationInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!settingLocationText && latitude != null) {
                    latitude = null;
                    longitude = null;
                    showCoordinates();
                }
            }
        });
    }

    private void fillForm(Item item) {
        nameInput.setText(item.getName());
        descriptionInput.setText(item.getDescription());
        locationInput.setText(item.getLocation());
        String[] categories = getResources().getStringArray(R.array.categories);
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(item.getCategory())) {
                categorySpinner.setSelection(i);
                break;
            }
        }
        if (item.getType() == Item.Type.LOST) {
            typeGroup.check(R.id.radio_lost);
        } else {
            typeGroup.check(R.id.radio_found);
        }
        latitude = item.getLatitude();
        longitude = item.getLongitude();
        photoUri = item.getPhoto();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_PHOTO, photoUri);
        if (pendingCameraFile != null) {
            // The activity can be recreated while the camera app is open.
            outState.putString(STATE_PENDING_CAMERA_PHOTO, pendingCameraFile.getAbsolutePath());
        }
        if (latitude != null && longitude != null) {
            outState.putDouble(STATE_LAT, latitude);
            outState.putDouble(STATE_LNG, longitude);
        }
    }

    @Override
    protected void onDestroy() {
        if (locationCancellation != null) {
            locationCancellation.cancel();
        }
        super.onDestroy();
    }

    // ---- Saving ----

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

        boolean ok;
        if (editingItem == null) {
            String today = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault()).format(new Date());
            Item item = new Item(name, description, category, today, location, type);
            item.setCoordinates(latitude, longitude);
            item.setPhoto(photoUri);
            item.setOwnerUsername(SessionManager.getUsername(this));
            ok = repository.insert(item) != -1;
            if (ok) {
                Toast.makeText(this, R.string.toast_item_added, Toast.LENGTH_SHORT).show();
            }
        } else {
            editingItem.setName(name);
            editingItem.setDescription(description);
            editingItem.setCategory(category);
            editingItem.setLocation(location);
            editingItem.setType(type);
            editingItem.setCoordinates(latitude, longitude);
            editingItem.setPhoto(photoUri);
            ok = repository.update(editingItem);
            if (ok) {
                Toast.makeText(this, R.string.toast_item_updated, Toast.LENGTH_SHORT).show();
            }
        }

        if (ok) {
            finish();
        } else {
            Toast.makeText(this, R.string.toast_save_failed, Toast.LENGTH_SHORT).show();
        }
    }

    // ---- Location ----

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCurrentLocation() {
        if (hasLocationPermission()) {
            fetchLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    private void onLocationPermissionResult(Map<String, Boolean> result) {
        if (hasLocationPermission()) {
            fetchLocation();
        } else {
            Toast.makeText(this, R.string.toast_location_permission_denied,
                    Toast.LENGTH_LONG).show();
        }
    }

    @SuppressLint("MissingPermission") // checked in requestCurrentLocation()
    private void fetchLocation() {
        setLocationLoading(true);
        locationCancellation = new CancellationTokenSource();
        locationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY,
                        locationCancellation.getToken())
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        onLocationReceived(location);
                    } else {
                        // No fresh fix (e.g. emulator without GPS) - try the last known one.
                        locationClient.getLastLocation()
                                .addOnSuccessListener(this, last -> {
                                    if (last != null) {
                                        onLocationReceived(last);
                                    } else {
                                        onLocationFailed();
                                    }
                                })
                                .addOnFailureListener(this, e -> onLocationFailed());
                    }
                })
                .addOnFailureListener(this, e -> onLocationFailed());
    }

    private void onLocationReceived(Location location) {
        latitude = location.getLatitude();
        longitude = location.getLongitude();
        showCoordinates();
        Toast.makeText(this, R.string.toast_location_found, Toast.LENGTH_SHORT).show();
        lookUpAddress(location.getLatitude(), location.getLongitude());
    }

    private void onLocationFailed() {
        setLocationLoading(false);
        Toast.makeText(this, R.string.toast_location_unavailable, Toast.LENGTH_LONG).show();
    }

    /** Converts the coordinates to a readable address and puts it in the location field. */
    @SuppressWarnings("deprecation")
    private void lookUpAddress(double lat, double lng) {
        if (!Geocoder.isPresent()) {
            setLocationLoading(false);
            return;
        }
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            geocoder.getFromLocation(lat, lng, 1, new Geocoder.GeocodeListener() {
                @Override
                public void onGeocode(@NonNull List<Address> addresses) {
                    runOnUiThread(() -> onAddressFound(addresses));
                }

                @Override
                public void onError(@Nullable String errorMessage) {
                    runOnUiThread(() -> setLocationLoading(false));
                }
            });
        } else {
            // The old Geocoder call blocks, so run it off the main thread.
            new Thread(() -> {
                List<Address> addresses = null;
                try {
                    addresses = geocoder.getFromLocation(lat, lng, 1);
                } catch (IOException | IllegalArgumentException ignored) {
                    // No network or invalid coordinates: keep the coordinates only.
                }
                List<Address> result = addresses;
                runOnUiThread(() -> onAddressFound(result));
            }).start();
        }
    }

    private void onAddressFound(@Nullable List<Address> addresses) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        setLocationLoading(false);
        if (addresses == null || addresses.isEmpty()) {
            return;
        }
        setLocationText(formatAddress(addresses.get(0)));
    }

    /** Puts an address found by the Geocoder into the field without clearing the coordinates. */
    private void setLocationText(String text) {
        if (TextUtils.isEmpty(text)) {
            return;
        }
        settingLocationText = true;
        locationInput.setText(text);
        locationInput.setSelection(text.length());
        settingLocationText = false;
        locationLayout.setError(null);
    }

    // ---- Address search (typed address -> coordinates) ----

    /** Looks up the typed address in Skopje and stores its coordinates. */
    @SuppressWarnings("deprecation")
    private void findAddress() {
        locationLayout.setError(null);
        String query = textOf(locationInput);
        if (TextUtils.isEmpty(query)) {
            locationLayout.setError(getString(R.string.error_location_required));
            Toast.makeText(this, R.string.toast_address_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Geocoder.isPresent()) {
            Toast.makeText(this, R.string.toast_geocoder_unavailable, Toast.LENGTH_LONG).show();
            return;
        }
        hideKeyboard();
        setLocationLoading(true);

        String fullQuery = query + GEOCODE_CITY_SUFFIX;
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            geocoder.getFromLocationName(fullQuery, 1, new Geocoder.GeocodeListener() {
                @Override
                public void onGeocode(@NonNull List<Address> addresses) {
                    runOnUiThread(() -> onAddressSearchResult(addresses));
                }

                @Override
                public void onError(@Nullable String errorMessage) {
                    runOnUiThread(() -> onAddressSearchResult(null));
                }
            });
        } else {
            // The old Geocoder call blocks, so run it off the main thread.
            new Thread(() -> {
                List<Address> addresses = null;
                try {
                    addresses = geocoder.getFromLocationName(fullQuery, 1);
                } catch (IOException | IllegalArgumentException ignored) {
                    // No network or bad input: treated as "not found" below.
                }
                List<Address> result = addresses;
                runOnUiThread(() -> onAddressSearchResult(result));
            }).start();
        }
    }

    private void onAddressSearchResult(@Nullable List<Address> addresses) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        setLocationLoading(false);
        Address address = (addresses == null || addresses.isEmpty()) ? null : addresses.get(0);
        if (address == null || !address.hasLatitude() || !address.hasLongitude()) {
            Toast.makeText(this, R.string.toast_address_not_found, Toast.LENGTH_LONG).show();
            return;
        }
        latitude = address.getLatitude();
        longitude = address.getLongitude();
        setLocationText(formatAddress(address));
        showCoordinates();
        Toast.makeText(this, R.string.toast_location_found, Toast.LENGTH_SHORT).show();
    }

    // ---- Map picker (osmdroid) ----

    private void openMapPicker() {
        Intent intent = new Intent(this, MapPickerActivity.class);
        if (latitude != null && longitude != null) {
            intent.putExtra(MapPickerActivity.EXTRA_LATITUDE, latitude.doubleValue());
            intent.putExtra(MapPickerActivity.EXTRA_LONGITUDE, longitude.doubleValue());
        }
        mapPickerLauncher.launch(intent);
    }

    private void onMapPicked(ActivityResult result) {
        Intent data = result.getData();
        if (result.getResultCode() != RESULT_OK || data == null
                || !data.hasExtra(MapPickerActivity.EXTRA_LATITUDE)
                || !data.hasExtra(MapPickerActivity.EXTRA_LONGITUDE)) {
            return; // cancelled
        }
        double lat = data.getDoubleExtra(MapPickerActivity.EXTRA_LATITUDE, 0);
        double lng = data.getDoubleExtra(MapPickerActivity.EXTRA_LONGITUDE, 0);
        latitude = lat;
        longitude = lng;
        showCoordinates();
        // Fill the location field with the address at the picked point, when one is found.
        setLocationLoading(true);
        lookUpAddress(lat, lng);
    }

    private void hideKeyboard() {
        InputMethodManager imm = ContextCompat.getSystemService(this, InputMethodManager.class);
        if (imm != null) {
            imm.hideSoftInputFromWindow(locationInput.getWindowToken(), 0);
        }
    }

    private static String formatAddress(Address address) {
        // getAddressLine(0) is the full one-line address, e.g. "Bul. Partizanski Odredi 3, Skopje".
        if (address.getMaxAddressLineIndex() >= 0 && address.getAddressLine(0) != null) {
            return address.getAddressLine(0);
        }
        StringBuilder sb = new StringBuilder();
        String[] parts = {address.getThoroughfare(), address.getSubThoroughfare(),
                address.getLocality()};
        for (String part : parts) {
            if (!TextUtils.isEmpty(part)) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(part);
            }
        }
        return sb.toString();
    }

    private void setLocationLoading(boolean loading) {
        locationProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
        locationButton.setEnabled(!loading);
        findAddressButton.setEnabled(!loading);
        pickOnMapButton.setEnabled(!loading);
    }

    private void showCoordinates() {
        if (latitude != null && longitude != null) {
            coordinatesView.setText(getString(R.string.label_coordinates, latitude, longitude));
            coordinatesView.setVisibility(View.VISIBLE);
        } else {
            coordinatesView.setVisibility(View.GONE);
        }
    }

    // ---- Photo ----

    private void onPhotoPicked(@Nullable Uri uri) {
        if (uri == null) {
            return; // user cancelled
        }
        try {
            // Keep read access after the app restarts, so the saved URI still works.
            getContentResolver().takePersistableUriPermission(uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException ignored) {
            // Some providers don't offer persistable permissions; the photo still works for now.
        }
        photoUri = uri.toString();
        showPhoto();
    }

    private void takePhoto() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    /** Creates an empty file in filesDir/photos and lets the camera app write the photo there. */
    private void launchCamera() {
        File dir = new File(getFilesDir(), "photos");
        if (!dir.isDirectory() && !dir.mkdirs()) {
            Toast.makeText(this, R.string.toast_photo_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        String name = "IMG_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
                .format(new Date()) + ".jpg";
        pendingCameraFile = new File(dir, name);
        Uri uri = FileProvider.getUriForFile(this,
                getPackageName() + ".fileprovider", pendingCameraFile);
        try {
            takePictureLauncher.launch(uri);
        } catch (ActivityNotFoundException e) {
            pendingCameraFile = null;
            Toast.makeText(this, R.string.toast_no_camera_app, Toast.LENGTH_SHORT).show();
        }
    }

    private void onPictureTaken(Boolean success) {
        File file = pendingCameraFile;
        pendingCameraFile = null;
        if (file == null) {
            return;
        }
        if (Boolean.TRUE.equals(success) && file.length() > 0) {
            // Stored like a gallery photo: the URI string goes into the DB.
            photoUri = FileProvider.getUriForFile(this,
                    getPackageName() + ".fileprovider", file).toString();
            showPhoto();
        } else {
            // Cancelled: don't leave an empty file behind.
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    private void showPhoto() {
        boolean hasPhoto = photoUri != null && loadPhoto(photoPreview, photoUri);
        photoPreview.setVisibility(hasPhoto ? View.VISIBLE : View.GONE);
        removePhotoButton.setVisibility(photoUri != null ? View.VISIBLE : View.GONE);
    }

    /** Largest width/height a photo is decoded at; camera photos are much bigger than needed. */
    private static final int MAX_PHOTO_SIZE_PX = 1600;

    /**
     * Shows the image at the URI in the ImageView, scaled down so big camera photos don't
     * run out of memory. Returns false if it can't be read.
     */
    public static boolean loadPhoto(ImageView view, String uri) {
        view.setImageDrawable(null);
        ContentResolver resolver = view.getContext().getContentResolver();
        Uri parsed = Uri.parse(uri);
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = resolver.openInputStream(parsed)) {
                BitmapFactory.decodeStream(in, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return false;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 1;
            while (Math.max(bounds.outWidth, bounds.outHeight) / (options.inSampleSize * 2)
                    >= MAX_PHOTO_SIZE_PX) {
                options.inSampleSize *= 2;
            }
            Bitmap bitmap;
            try (InputStream in = resolver.openInputStream(parsed)) {
                bitmap = BitmapFactory.decodeStream(in, null, options);
            }
            if (bitmap == null) {
                return false;
            }
            view.setImageBitmap(bitmap);
            return true;
        } catch (IOException | SecurityException | OutOfMemoryError e) {
            return false;
        }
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
