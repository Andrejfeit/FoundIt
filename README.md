# FoundIt

**FoundIt** е Андроид апликација која ги поврзува луѓето што **изгубиле** предмет во Скопје со
луѓето што го **пронашле**. Корисниците објавуваат изгубени и пронајдени предмети со категорија,
датум, локација (адреса, GPS или точка на мапа) и фотографија. Објавите може да се пребаруваат и
филтрираат, да се видат на мапа, може да се контактира лицето што го објавило предметот, а
предметите може да се поврзат (изгубен ↔ пронајден) и да се означат како вратени.

Проект по предметот *Андроид програмирање* (фази 24.11, 1.12 и 15.12.2026).

---

## Функционалности

| Барање од проектната задача | Каде е во апликацијата |
| --- | --- |
| Објавување изгубени / пронајдени предмети | **+** во Toolbar → *Report an item* (`AddItemActivity`) |
| Пребарување според категорија, локација и датум | Home: поле за пребарување (име **или локација**), филтер за категорија, статус и датум |
| Прикажување на локациите | Таб **Locations**: мапа со маркери + листа на предмети групирани по локација |
| Контакт меѓу двете лица | Копче *Contact* во деталите: повик, SMS или е-пошта |
| Враќање на предметот | *Found it!* / *This belongs to a lost item* → *Mark as returned* |
| Моментална локација и означување на местото | *Use my current location*, *Find address*, *Pick on map* во формата |
| Toolbar со мени | Пребарување/филтри, нова објава, профил, Lost / Found / мапа, одјава |
| Кориснички профил | *My profile* во менито (`ProfileActivity`) |
| Најава / регистрација | `LoginActivity`, `RegisterActivity` |

Детали:

- **Листи**: Home (сите предмети, најновите прво), Lost и Found. Секој ред има ознака
  *Lost/Found* и ознака за статус (*Open*, *Resolved*, *Returned*).
- **Детали за предмет**: фотографија, категорија, локација со координати, датум и опис.
  Лицето што го објавило предметот може да го уреди или избрише.
- **Контакт**: дијалог со опциите *Call* / *SMS* (ако лицето оставило телефон) и *Email*
  (ако оставило е-пошта). Секоја опција ја отвора соодветната апликација со подготвена порака
  за предметот.
- **Поврзување и враќање**: кај изгубен предмет *Found it!* ги нуди отворените пронајдени
  предмети (прво од истата категорија), или *Found it myself*. Кај пронајден предмет
  *This belongs to a lost item* го прави истото од другата страна. Двата предмети стануваат
  **Resolved**, се прикажува линк *Matched with: …* до другиот предмет, а
  *Mark as returned* ги означува двата како **Returned**.
- **Фотографии**: од галерија или со камера.
- **Мапа**: црвени маркери за изгубени, зелени за пронајдени и сиви за решени/вратени предмети.
  Допир на маркер отвора облаче, а допир на облачето ги отвора деталите. Допир на картичка
  со локација под мапата ја поместува мапата таму. Ако е дозволена локацијата, се гледа и
  моменталната позиција на корисникот.
- **Профил**: корисничко име и контакт, број на изгубени / пронајдени / решени објави,
  листа на сопствените објави и одјава.

---

## Инсталација

### Потребно

- Android Studio (понова верзија со поддршка за Android Gradle Plugin 9.x)
- JDK 17 или понов (доволен е JDK-то што доаѓа со Android Studio)
- Android SDK Platform 37 (апликацијата работи на **Android 7.0 / API 24** и понови)
- Интернет на уредот/емулаторот (за мапите и пребарувањето адреси)

Не е потребен API клуч.

### Од Android Studio

1. Клонирајте го репозиториумот:
   ```bash
   git clone https://github.com/g5bn2zfn79-png/FoundIt.git
   ```
2. Во Android Studio: **File → Open** и изберете ја папката `FoundIt`. Почекајте Gradle sync
   да заврши.
3. Стартувајте емулатор (слика *Google APIs* или *Google Play*, за да работат локацијата и
   камерата) или поврзете телефон со вклучено USB debugging.
4. Притиснете **Run ▶** (конфигурација `app`).

### Од командна линија

```bash
./gradlew assembleDebug    # го гради app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug     # го инсталира на поврзаниот уред/емулатор
```

### Совети за емулаторот

- Поставете локација во Скопје преку *Extended controls (⋯) → Location* пред да користите
  *Use my current location*.
- За почеток со празна база: `adb shell pm clear com.example.foundit`

---

## Користење

1. **Регистрација**: корисничко име, телефон и/или е-пошта (задолжително е барем едно од двете;
   се прикажуваат на другите кога ќе притиснат *Contact*) и лозинка. Потоа **најава**. Корисникот останува најавен сè додека не
   избере *Logout*.
2. **Прегледување**: долната навигација менува меѓу *Home*, *Lost*, *Found* и *Locations*.
   Истото може и од менито во Toolbar (*Lost items*, *Found items*, *Map of locations*).
3. **Пребарување**: иконата 🔍 во Toolbar го отвора Home со курсор во полето за пребарување.
   Внесете дел од името или локацијата (на пр. „Mall“) и користете ги филтрите за категорија,
   статус (*Any / Open / Resolved*) и датум.
4. **Нова објава**: **+** во Toolbar. Внесете име, опис и категорија и изберете *Lost* или
   *Found*. Локацијата се поставува на еден од три начини:
   - внесете адреса и **Find address** (се бара во Скопје),
   - **Use my current location**, или
   - **Pick on map**, допрете го точното место и **Confirm**.

   По желба додадете фотографија (**Choose from gallery** или **Take photo**) и **Save item**.
5. **Детали**: отворете предмет од листа или од маркер на мапата. **Contact** нуди повик, SMS
   или е-пошта до лицето што го објавило. Сопствените објави имаат **Edit** и **Delete**.
6. **Затворање на случајот**: на вашиот изгубен предмет **Found it!** и изберете го
   соодветниот пронајден предмет (или *Found it myself*). Наоѓачот може истото со
   **This belongs to a lost item**. Кога предметот ќе се предаде, **Mark as returned**.
7. **Профил**: менито → **My profile** ги покажува вашите податоци, статистика и објави.

Базата доаѓа со шест примерни предмети, за листите и мапата да не се празни при прво
стартување. Тие припаѓаат на демо корисникот, па *Contact* работи и на нив:

| Корисничко име | Лозинка | Телефон | Е-пошта |
| --- | --- | --- | --- |
| `demo` | `demo123` | +38970123456 | demo@foundit.mk |

Најавете се како `demo` за да ги уредувате или решавате примерните предмети.

---

## Архитектура

Апликацијата е напишана во **Java** со AndroidX views (без Kotlin и Compose). Податоците се
чуваат во локална **SQLite** база. Екраните се активности и фрагменти кои читаат и пишуваат
податоци преку repository класи.

```
┌───────────────────────── UI ─────────────────────────┐
│ LoginActivity ─► MainActivity (Toolbar + BottomNav)  │
│ RegisterActivity     ├─ HomeFragment ┐               │
│                      ├─ LostFragment ├─ BaseItemListFragment
│                      ├─ FoundFragment┘  (RecyclerView + ItemAdapter)
│                      └─ LocationsFragment (osmdroid мапа + LocationAdapter)
│ DetailsActivity ◄── id на предметот во Intent extra  │
│ AddItemActivity (нов / уреди) ─► MapPickerActivity   │
│ ProfileActivity (од менито)                          │
└──────────────┬───────────────────────────────────────┘
               │ ItemRepository / UserRepository
┌──────────────▼───────────────────────────────────────┐
│ DatabaseHelper (SQLiteOpenHelper) → foundit.db       │
│   табели: items, users                               │
└──────────────────────────────────────────────────────┘
```

### Активности

| Активност | Улога |
| --- | --- |
| `LoginActivity` | Почетен екран. Најава, или директно `MainActivity` ако веќе постои сесија. |
| `RegisterActivity` | Креирање профил: корисничко име, телефон и/или е-пошта (барем едно задолжително), лозинка. |
| `MainActivity` | Toolbar со мени и `BottomNavigationView` што ги менува четирите фрагменти. |
| `DetailsActivity` | Еден предмет (се вчитува по id од Intent): контакт, уредување, бришење, поврзување, враќање, линк *Matched with*. |
| `AddItemActivity` | Форма за нов предмет или уредување (со `EXTRA_ITEM_ID`). Локација (Geocoder, GPS, мапа) и фотографија (галерија, камера). |
| `MapPickerActivity` | Мапа на цел екран. Допир поставува маркер, *Confirm* враќа ширина/должина како резултат. |
| `ProfileActivity` | Профил на најавениот корисник: податоци, статистика, сопствени објави, одјава. |

### Фрагменти

| Фрагмент | Улога |
| --- | --- |
| `HomeFragment` | Сите предмети со пребарување (име или локација) и филтри за категорија, статус и датум. |
| `LostFragment` / `FoundFragment` | Предмети од еден тип. |
| `BaseItemListFragment` | Заеднички RecyclerView код за трите листи. |
| `LocationsFragment` | Мапа со обоени маркери и облачиња, и листа на локации. |

### Податочен слој (`db/`, `models/`)

- `DatabaseHelper`: еден заеднички `SQLiteOpenHelper`. Ги креира табелите, ги внесува демо
  корисникот и примерните предмети и ги надградува старите бази во `onUpgrade` без губење
  податоци (v1 → v2: статус и поврзување; v2 → v3: посебни телефон/е-пошта и демо корисник).
- `ItemRepository`: креирање, читање, ажурирање и бришење на предмети, пребарување/филтри,
  кандидати за поврзување, `resolve()` и `markReturned()` (во трансакција, па двата поврзани
  предмети секогаш се менуваат заедно).
- `UserRepository`: регистрација и најава. Лозинките се чуваат како SHA-256 hash.
- `Item`: моделот, со `Type` (LOST/FOUND) и `Status` (OPEN/RESOLVED/RETURNED).
- `User`: корисничко име, телефон и е-пошта на корисникот.

**Табела `items`** (верзија на базата 3)

| Колона | Тип | Забелешка |
| --- | --- | --- |
| `id` | INTEGER PK | autoincrement |
| `name`, `description`, `category` | TEXT | |
| `date` | TEXT | `dd.MM.yyyy` |
| `location` | TEXT | адреса / име на место |
| `latitude`, `longitude` | REAL | може да се празни |
| `type` | TEXT | `LOST` или `FOUND` |
| `photo` | TEXT | content URI на фотографијата, може да е празно |
| `owner_username` | TEXT | кој го објавил (`demo` кај примерните) |
| `status` | TEXT | `OPEN` (стандардно), `RESOLVED`, `RETURNED` |
| `matched_item_id` | INTEGER | id на поврзаниот предмет од другиот тип, може да е празно |
| `resolved_date` | TEXT | може да е празно |
| `returned` | INTEGER | знаменце од верзија 1, синхронизирано со `status = RETURNED` |

**Табела `users`**: `id`, `username` (уникатно), `password` (SHA-256), `phone`, `email`
(барем едно е пополнето) и `contact` (старо поле од v1/v2, се пополнува за компатибилност).

### Останато

- `adapters/ItemAdapter`, `adapters/LocationAdapter`: RecyclerView адаптери за картичките со
  предмети и со локации.
- `utils/SessionManager`: го памети најавениот корисник во SharedPreferences.
- `utils/MapUtils`: заедничко подесување на osmdroid (user agent, Esri tiles, центар Скопје).
- `utils/InsetsHelper`: padding за edge-to-edge приказот.
- Фотографиите од камерата се чуваат во приватната папка `files/photos/` и се споделуваат со
  апликацијата за камера преку `FileProvider`.

### Библиотеки

| Библиотека | За што |
| --- | --- |
| AndroidX AppCompat, Material Components, RecyclerView, ConstraintLayout, Activity | UI |
| Google Play Services Location (`FusedLocationProviderClient`) | моментална локација |
| osmdroid 6.1.20 | мапи (`MapPickerActivity`, `LocationsFragment`) |
| Android `Geocoder` | адреса ↔ координати |

### Зошто osmdroid наместо Google Maps

Задачата предлага Google Map. Апликацијата користи **osmdroid** со **Esri World Street Map**
tiles, бидејќи не бараат API клуч ни billing сметка, па проектот се гради и работи веднаш по
клонирањето. Серверите на OpenStreetMap ги блокираат вакви апликации (HTTP 403, tile usage
policy), а Carto бара клуч, па се користат Esri tiles. На секоја мапа стои „Tiles © Esri“.

### Дозволи

| Дозвола | Зошто |
| --- | --- |
| `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` | *Use my current location* и позицијата на мапата (се бара при користење) |
| `CAMERA` | *Take photo* (се бара при користење) |
| `INTERNET`, `ACCESS_NETWORK_STATE` | tiles за мапата |

---

## Структура на проектот

```
app/src/main/
├── AndroidManifest.xml
├── java/com/example/foundit/
│   ├── *Activity.java          Login, Register, Main, Details, AddItem, MapPicker, Profile
│   ├── fragments/              Home, Lost, Found, Locations, BaseItemList
│   ├── adapters/               ItemAdapter, LocationAdapter
│   ├── db/                     DatabaseHelper, ItemRepository, UserRepository
│   ├── models/                 Item, User
│   └── utils/                  SessionManager, MapUtils, InsetsHelper
└── res/                        layouts, менија, drawables, strings, colors, xml/file_paths.xml
```
