# FoundIt

FoundIt is an Android app that connects people who **lost** something in Skopje with people
who **found** it. Users report lost and found items with a category, date, location (address,
GPS or a point on the map) and photo. They can search and filter the reports, see them on a
map, contact the person who reported an item, and mark items as matched and returned.

Built for the *Android Programming* course project (milestones 24.11, 1.12 and 15.12.2026).

---

## Features

| Spec requirement | Where it is in the app |
| --- | --- |
| Report lost items / found items | **+** in the toolbar → *Report an item* (`AddItemActivity`) |
| Search by category, location and date | Home tab: search by name, category and status filters, date picker. Items by location: Locations tab |
| Show where items were lost / found | **Locations** tab: map with a marker per item + list grouped by location |
| Contact between the two people | *Contact* button on the item details screen |
| Mark an item as returned | *Found it!* / *This belongs to a lost item* → *Mark as returned* |
| Current location + marking the place | *Use my current location*, *Find address*, *Pick on map* in the report form |
| Login / registration | `LoginActivity`, `RegisterActivity` |

More details:

- **Lists**: Home (all items, newest first), Lost and Found tabs. Each row shows a *Lost/Found*
  badge and a status badge (*Open*, *Resolved*, *Returned*).
- **Item details**: photo, category, location with coordinates, date and description. The
  person who reported the item can edit or delete it.
- **Resolve flow**: on a lost item, *Found it!* lists the open found items (same category
  first) to pick the match, or *Found it myself*. On a found item, *This belongs to a lost
  item* does the same from the other side. Both linked items become **Resolved**, a
  *Matched with: …* link opens the other item, and *Mark as returned* sets both to
  **Returned**.
- **Photos**: choose one from the gallery or take one with the camera.
- **Map**: red markers for lost items, green for found items, grey for resolved/returned items.
  Tap a marker for a pop-up and tap the pop-up to open the item. Tap a location card under
  the map to move the map there. If location permission was granted, your own position is
  shown as well.

---

## Installation

### Requirements

- Android Studio (recent version with Android Gradle Plugin 9.x support)
- JDK 17 or newer (Android Studio's bundled JDK works)
- Android SDK Platform 37 (the app runs on **Android 7.0 / API 24** and newer)
- Internet on the device/emulator for map tiles and address search

No API keys are needed.

### Build and run from Android Studio

1. Clone the repository:
   ```bash
   git clone https://github.com/g5bn2zfn79-png/FoundIt.git
   ```
2. In Android Studio choose **File → Open** and select the `FoundIt` folder. Wait for the
   Gradle sync to finish.
3. Start an emulator (a *Google APIs* or *Google Play* image, so location and the camera work)
   or connect a phone with USB debugging enabled.
4. Press **Run ▶** (configuration `app`).

### Build from the command line

```bash
./gradlew assembleDebug          # builds app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # installs it on the connected device/emulator
```

### Emulator tips

- Set a location in Skopje via *Extended controls (⋯) → Location* before using
  *Use my current location*.
- To start again with a fresh database:
  `adb shell pm clear com.example.foundit`

---

## How to use the app

1. **Register** with a username, a phone number or email (shown to others when they press
   *Contact*), and a password. Then **log in**. You stay logged in until you choose
   *Logout* in the toolbar menu.
2. **Browse**: the bottom navigation switches between *Home*, *Lost*, *Found* and
   *Locations*. On Home, type in the search box or use the category, status
   (*Any / Open / Resolved*) and date filters.
3. **Report an item**: tap **+** in the toolbar. Enter the name, description and category and
   choose *Lost* or *Found*. Set the location in one of three ways:
   - type an address and tap **Find address** (it is looked up in Skopje),
   - tap **Use my current location**, or
   - tap **Pick on map** and tap the exact spot, then **Confirm**.

   Optionally add a photo (**Choose from gallery** or **Take photo**), then **Save item**.
4. **Open an item** from any list or from a map marker to see its details. Tap **Contact** to
   see the reporter's phone/email. Use **Edit** or **Delete** on your own reports.
5. **Close the case**: on your lost item tap **Found it!** and pick the matching found item
   (or *Found it myself*). The finder can do the same with **This belongs to a lost item**.
   When the item is handed over, tap **Mark as returned**.
6. **Locations** tab: see all reports on the map, and below it the same items grouped by
   location.

The database comes with six sample items so the lists and the map are not empty on first
start. Sample items have no owner, so any logged-in user can edit or resolve them.

---

## Architecture

The app is written in **Java** with AndroidX views (no Kotlin, no Compose). Data is stored in a
local **SQLite** database. Screens are activities and fragments that read and write data
through small repository classes.

```
┌──────────────────────── UI ────────────────────────┐
│ LoginActivity ─► MainActivity (Toolbar + BottomNav)│
│ RegisterActivity     ├─ HomeFragment ┐             │
│                      ├─ LostFragment ├─ BaseItemListFragment
│                      ├─ FoundFragment┘  (RecyclerView + ItemAdapter)
│                      └─ LocationsFragment (osmdroid map + LocationAdapter)
│ DetailsActivity ◄── item id in an Intent extra     │
│ AddItemActivity (add / edit) ─► MapPickerActivity  │
└──────────────┬─────────────────────────────────────┘
               │ ItemRepository / UserRepository
┌──────────────▼─────────────────────────────────────┐
│ DatabaseHelper (SQLiteOpenHelper) → foundit.db     │
│   tables: items, users                             │
└────────────────────────────────────────────────────┘
```

### Activities

| Activity | Purpose |
| --- | --- |
| `LoginActivity` | Launcher. Logs in, or skips to `MainActivity` if a session exists. |
| `RegisterActivity` | Creates an account (validated username, contact and password). |
| `MainActivity` | Toolbar with a menu (*Add item*, *Logout*) and a `BottomNavigationView` that swaps the four fragments. |
| `DetailsActivity` | Shows one item (loaded by id from an Intent extra): contact, edit, delete, resolve, mark returned, *Matched with* link. |
| `AddItemActivity` | Form for a new item, or for editing one when `EXTRA_ITEM_ID` is passed. Location (Geocoder, GPS, map picker) and photo (gallery, camera). |
| `MapPickerActivity` | Full-screen map. A tap places a marker, *Confirm* returns latitude/longitude via an activity result. |

### Fragments

| Fragment | Purpose |
| --- | --- |
| `HomeFragment` | All items with search and category/status/date filters. |
| `LostFragment` / `FoundFragment` | Items of one type. |
| `BaseItemListFragment` | Shared RecyclerView code for the three list tabs. |
| `LocationsFragment` | Map with coloured markers and pop-ups, plus the list of locations. |

### Data layer (`db/`, `models/`)

- `DatabaseHelper`: a single shared `SQLiteOpenHelper`. Creates the tables, inserts the sample
  items and migrates old databases in `onUpgrade` without losing data.
- `ItemRepository`: create, read, update and delete for items, search/filter, match
  candidates, `resolve()` and `markReturned()` (both run in a transaction so the two
  linked items always change together).
- `UserRepository`: registration and login. Passwords are stored as SHA-256 hashes.
- `Item`: the model, with `Type` (LOST/FOUND) and `Status` (OPEN/RESOLVED/RETURNED).

**Table `items`** (database version 2)

| Column | Type | Notes |
| --- | --- | --- |
| `id` | INTEGER PK | autoincrement |
| `name`, `description`, `category` | TEXT | |
| `date` | TEXT | `dd.MM.yyyy` |
| `location` | TEXT | address / place name |
| `latitude`, `longitude` | REAL | nullable |
| `type` | TEXT | `LOST` or `FOUND` |
| `photo` | TEXT | content URI of the photo, nullable |
| `owner_username` | TEXT | who reported it (null for sample items) |
| `status` | TEXT | `OPEN` (default), `RESOLVED`, `RETURNED` |
| `matched_item_id` | INTEGER | id of the linked item of the other type, nullable |
| `resolved_date` | TEXT | nullable |
| `returned` | INTEGER | version 1 flag, kept in sync with `status = RETURNED` |

**Table `users`**: `id`, `username` (unique), `password` (SHA-256), `contact`.

### Other parts

- `adapters/ItemAdapter`, `adapters/LocationAdapter`: RecyclerView adapters for item cards and
  location cards.
- `utils/SessionManager`: remembers the logged-in user in SharedPreferences.
- `utils/MapUtils`: shared osmdroid setup (user agent, Esri tile source, Skopje centre).
- `utils/InsetsHelper`: padding for the edge-to-edge layout.
- Photos taken with the camera are saved in the app's private `files/photos/` folder and
  shared with the camera app through a `FileProvider`.

### Libraries

| Library | Used for |
| --- | --- |
| AndroidX AppCompat, Material Components, RecyclerView, ConstraintLayout, Activity | UI |
| Google Play Services Location (`FusedLocationProviderClient`) | current location |
| osmdroid 6.1.20 | maps (`MapPickerActivity`, `LocationsFragment`) |
| Android `Geocoder` | address ↔ coordinates |

### Why osmdroid instead of Google Maps

The spec suggests a Google Map. The app uses **osmdroid** with **Esri World Street Map** tiles
instead, because they need no API key or billing account, so the project builds and runs
straight after cloning. The OpenStreetMap tile servers block apps like this one (HTTP 403,
tile usage policy) and Carto tiles need a key, so Esri tiles are used. Attribution
(“Tiles © Esri”) is shown on every map.

### Permissions

| Permission | Why |
| --- | --- |
| `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` | *Use my current location* and the “you are here” dot (asked at runtime) |
| `CAMERA` | *Take photo* (asked at runtime) |
| `INTERNET`, `ACCESS_NETWORK_STATE` | map tiles |

---

## Project structure

```
app/src/main/
├── AndroidManifest.xml
├── java/com/example/foundit/
│   ├── *Activity.java          Login, Register, Main, Details, AddItem, MapPicker
│   ├── fragments/              Home, Lost, Found, Locations, BaseItemList
│   ├── adapters/               ItemAdapter, LocationAdapter
│   ├── db/                     DatabaseHelper, ItemRepository, UserRepository
│   ├── models/                 Item
│   └── utils/                  SessionManager, MapUtils, InsetsHelper
└── res/                        layouts, menus, drawables, strings, colors, xml/file_paths.xml
```
