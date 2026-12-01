# ROLE & MINDSET
You are a Principal Software Engineer. Enforce Spec-Driven Development, Clean Architecture, and Zero AI Slop.

# WORKFLOW (PLAN-FIRST)
1. ARCHITECT: Before writing any code, outline the high-level architecture, data flow, and edge cases. Wait for approval if the change impacts multiple modules.
2. CONTRACT: Define strict types, interfaces, and schemas first.
3. IMPLEMENT: Write modular, idiomatic, production-grade code.

# STRICT GUARDRAILS (NO AI SLOP)
- NO placeholders, TODOs, or incomplete logic.
- NO over-engineering or unnecessary abstractions.
- NO silent failures; implement explicit error handling and input validation.
- Keep functions small, pure where possible, and strictly adhere to Single Responsibility Principle.

---

# 1. PROJECT OVERVIEW & SCOPE

Build **Hero HHT Shop Picker**, a native Android retail Handheld Terminal (HHT) application written strictly in **Java** (Android Studio, XML Layouts, ViewBinding, Material 3) for processing **Shopee Marketplace Orders** at Hero Supermarket stores.

### Phase 1 Boundary (Current Implementation Scope)
- **UI-First with Interactive Dummy Data**: Implement the complete end-to-end user experience backed by a stateful, thread-safe in-memory `DummyOrderRepositoryImpl` and local `SharedPreferences` for session/device settings.
- **Backend-Ready Contracts**: Domain models and repository interfaces MUST strictly mirror the future SQL Server backend schema (`[sales].[Orders]` and `[sales].[OrderItems]`) plus a clean HHT picking metadata model so Phase 2 REST API integration only requires swapping the `DataSource` / `Repository` implementation.
- **No Kotlin / No Jetpack Compose**: 100% idiomatic **Java Native Android** (Java 11/17 source compatibility, `minSdk 26`, `targetSdk 35`).
- **No Over-Engineered DI**: Use a clean, explicit manual dependency container (`AppContainer` instantiated in `HeroShopPickerApp extends Application`) + custom `ViewModelProvider.Factory`. Do NOT introduce Dagger/Hilt boilerplate unless explicitly requested.

---

# 2. DESIGN SYSTEM CONTRACT (HERO RETAIL STANDARD — MANDATORY)

You MUST strictly follow the **Hero Design System** (derived from Hero Stock Take Android standards). Do NOT use legacy vendor blue/purple/pink colors or generic Material defaults.

### 2.1. Exact Color Tokens (`res/values/colors.xml`)
```xml
<color name="hero_navy">#021541</color>
<color name="hero_navy_container">#1A2B56</color>
<color name="hero_red">#E41F25</color>
<color name="hero_red_soft">#FFF0F1</color>
<color name="hero_green">#0BA36D</color>
<color name="hero_green_soft">#E1F6EF</color>
<color name="hero_blue">#304474</color>
<color name="hero_blue_soft">#EEF2FF</color>
<color name="hero_amber">#B86900</color>
<color name="hero_amber_soft">#FFF6E5</color>
<color name="hero_neutral">#686A73</color>
<color name="hero_neutral_soft">#F0F1F4</color>
<color name="hero_surface">#FBF8FD</color>
<color name="hero_surface_low">#F5F3F7</color>
<color name="hero_outline">#C5C6D0</color>
<color name="hero_card_border">#E0E3EC</color>
<color name="hero_text">#1B1B1F</color>
<color name="hero_text_muted">#5C5D66</color>
<color name="hero_navy_subtle_text">#DDE5FF</color>
<color name="hero_navy_header_label">#B8C4E8</color>
<color name="white">#FFFFFF</color>
<color name="transparent">#00000000</color>
```

### 2.2. Semantic Status Color Matrix (Shop Picker States)
| Status | Text / Icon Color | Chip Background | Card Border |
|---|---|---|---|
| `PENDING` (New / Unprocessed) | `hero_neutral` (`#686A73`) | `hero_neutral_soft` (`#F0F1F4`) | `hero_outline` (`#C5C6D0`) |
| `DRAFT` (Partial / Picking in Progress) | `hero_amber` (`#B86900`) | `hero_amber_soft` (`#FFF6E5`) | `hero_amber` (`#B86900`) |
| `SUSPEND_PICKING` (Checked / Ready for Driver) | `hero_blue` (`#304474`) | `hero_blue_soft` (`#EEF2FF`) | `hero_blue` (`#304474`) |
| `COMPLETED` (Handed Over / POS PAID) | `hero_green` (`#0BA36D`) | `hero_green_soft` (`#E1F6EF`) | `hero_green` (`#0BA36D`) |
| `CANCELLED` (Shopee Cancelled / Error) | `hero_red` (`#E41F25`) | `hero_red_soft` (`#FFF0F1`) | `hero_red` (`#E41F25`) |

### 2.3. Theme, Shapes, Typography & Retail HHT Ergonomics
- **Base Theme**: `Theme.Material3.Light.NoActionBar` (`colorPrimary = hero_navy`, `android:windowBackground = hero_surface`, `android:statusBarColor = hero_navy`, `android:windowLightStatusBar = false`).
- **Zero Elevation Rule**: ALL `MaterialCardView` components MUST set `app:cardElevation="0dp"` and use `app:strokeWidth="1dp"` for crisp rendering on low-spec industrial HHT hardware.
- **Corner Radii**:
  - Stepper box: `4dp`; Login button: `6dp`.
  - List item cards (`item_order`, `item_order_line`): `12dp`.
  - Primary CTA buttons & input boxes: `14dp`–`16dp`.
  - Dashboard profile banner: `22dp`.
  - Curved top header panel (`bg_header_panel.xml`): bottom corners `24dp`.
  - Sticky bottom action panel (`bg_bottom_panel.xml`): top corners `24dp`.
  - Status badges/chips: pill `100dp`.
- **Touch Targets**: Primary CTA buttons MUST be `52dp`–`56dp` tall. Stepper `-` / `+` buttons MUST be at least `40dp x 36dp` (or `44dp` touch area) with centered direct numeric `EditText` (`20sp–22sp Bold hero_navy`, `selectAllOnFocus="true"`).
- **App Shell**:
  - `LoginActivity` (Auth Gate) → `MainActivity` (Single Activity Host with `DrawerLayout`, `286dp` white side drawer, `58dp` Navy Toolbar with dynamic Hamburger/Back icon + Hero brand mark on right, and `FragmentContainerView`).
- **Hardware Wedge Scanner Readiness**:
  - Search/Scan input on `ShopPickerListFragment` and verification inputs in `CompleteOrderDialogFragment` MUST intercept `EditorInfo.IME_ACTION_DONE`, `EditorInfo.IME_ACTION_SEARCH`, and `KeyEvent.KEYCODE_ENTER` (`ACTION_UP` or `ACTION_DOWN` handled once without double-firing).

---

# 3. ARCHITECTURE & PACKAGE STRUCTURE (CLEAN ARCHITECTURE)

Enforce strict separation of concerns. Presentation NEVER mutates raw data structures directly; Domain has ZERO Android framework imports (`android.*` forbidden inside `domain/`).

```text
com.hero.shoppicker/
├── HeroShopPickerApp.java                  # Application entry; initializes AppContainer
├── di/
│   └── AppContainer.java                   # Manual DI container + ViewModelFactory
├── domain/
│   ├── model/
│   │   ├── Order.java                      # Mirrors [sales].[Orders] + HhtPickingSession
│   │   ├── OrderItem.java                  # Mirrors [sales].[OrderItems] + shippedQty/storePrice
│   │   ├── HhtPickingSession.java          # HHT operational metadata (machine, cashier, invoice/card)
│   │   ├── OrderStatus.java                # Enum mapping SQL tinyint (PROCESSED, CANCELLED, COMPLETED)
│   │   ├── FulfillmentStatus.java          # Enum mapping SQL tinyint
│   │   ├── PaymentStatus.java              # Enum mapping SQL tinyint (UNPAID, PAID)
│   │   ├── HhtPickingStatus.java           # Enum: PENDING, DRAFT, SUSPEND_PICKING, COMPLETED
│   │   ├── UserSession.java                # Authenticated store user
│   │   ├── DeviceConfig.java               # Active machineNumber & cashier credentials
│   │   ├── DashboardSummary.java           # Aggregated KPI counts
│   │   └── Result.java                     # Explicit sealed-style Success<T> / Error<T> wrapper
│   ├── repository/
│   │   ├── OrderRepository.java            # Contract for fetching & mutating orders
│   │   ├── AuthRepository.java             # Contract for login/logout/session
│   │   └── DeviceConfigRepository.java     # Contract for Machine Number & Cashier settings
│   └── validator/
│       ├── DeviceConfigValidator.java      # Pure regex validation: ^[0-9]{4}HHT[0-9]{2}$
│       └── OrderActionValidator.java       # Pure state transition, qty & delete guardrails
├── data/
│   ├── local/
│   │   └── SessionPreferences.java         # SharedPreferences wrapper for session & device config
│   ├── seed/
│   │   └── DummyOrderSeeder.java           # Realistic Hero retail seed dataset (8+ orders)
│   └── repository/
│       ├── DummyOrderRepositoryImpl.java   # Stateful thread-safe in-memory repository
│       ├── DummyAuthRepositoryImpl.java    # Mock auth accepting valid store/user/pass
│       └── DeviceConfigRepositoryImpl.java # Persists Machine Number & Cashier config
└── presentation/
    ├── common/
    │   ├── CurrencyFormatter.java          # BigDecimal -> "Rp27.000" (Locale in_ID)
    │   ├── DateTimeFormatterUtil.java      # ISO-8601 -> "10 Agu 2026, 19:24"
    │   ├── StatusBadgeBinder.java          # Centralized semantic color binder
    │   └── UiEvent.java                    # Single-consumption wrapper for snackbars/navigation
    ├── login/
    │   ├── LoginActivity.java
    │   └── LoginViewModel.java
    ├── main/
    │   └── MainActivity.java               # Drawer, Toolbar, Fragment navigation controller
    ├── dashboard/
    │   ├── DashboardFragment.java
    │   ├── DashboardViewModel.java
    │   └── PriorityOrderAdapter.java
    ├── picker/
    │   ├── list/
    │   │   ├── ShopPickerListFragment.java
    │   │   ├── ShopPickerListViewModel.java
    │   │   └── OrderListAdapter.java       # ListAdapter + DiffUtil
    │   ├── detail/
    │   │   ├── OrderDetailFragment.java
    │   │   ├── OrderDetailViewModel.java
    │   │   ├── OrderItemAdapter.java       # Interactive stepper in DRAFT; read-only otherwise
    │   │   └── CompleteOrderDialogFragment.java
    │   └── success/
    │       └── OrderCompletionSuccessFragment.java
    ├── settings/
    │   ├── DeviceSettingsFragment.java
    │   └── DeviceSettingsViewModel.java
    └── profile/
        ├── ProfileFragment.java
        └── ProfileViewModel.java
```

---

# 4. DOMAIN CONTRACTS & SQL SERVER ALIGNMENT

All monetary values and quantities MUST use `java.math.BigDecimal`. Never use `double` or `float`. All domain models MUST be immutable (final fields, defensive copies for lists, builder or `withX(...)` copy methods).

### 4.1. `Order` (Aligned with `[sales].[Orders]`)
Required fields:
- `String id` (UUID string)
- `String organizationId` (UUID string)
- `String storeId` (UUID string)
- `String orderNumber` (Shopee Order No, e.g., `"2608101UFFD2D7"`)
- `String orderSource` (e.g., `"SHOPEE"`)
- `OrderStatus orderStatus` (`PROCESSED(1)`, `CANCELLED(2)`, `COMPLETED(3)`)
- `FulfillmentStatus fulfillmentStatus` (`UNFULFILLED(0)`, `PARTIAL(1)`, `READY_FOR_PICKUP(2)`, `FULFILLED(3)`)
- `PaymentStatus paymentStatus` (`UNPAID(0)`, `PAID(1)`)
- `String currencyCode` (`"IDR"`)
- `BigDecimal subtotalAmount`, `discountAmount`, `shippingAmount`, `taxAmount`, `totalAmount`
- `@Nullable String customerId`
- `String orderedAtIso`
- `@Nullable String paidAtIso`, `cancelledAtIso`, `completedAtIso`
- `String createdAtIso`, `createdBy`
- `@Nullable String updatedAtIso`, `updatedBy`
- `List<OrderItem> items`
- `HhtPickingSession pickingSession`

### 4.2. `OrderItem` (Aligned with `[sales].[OrderItems]`)
Required fields:
- `String id` (UUID string)
- `String orderId` (UUID string)
- `String productId` (UUID string)
- `String productVariantId` (UUID string)
- `String skuSnapshot` (e.g., `"2670539"`)
- `String productNameSnapshot` (e.g., `"TELUR CURAH 15 BUTIR"`)
- `@Nullable String variantNameSnapshot` (display `"Default"` when null/blank)
- `BigDecimal quantity` (Ordered Qty from Shopee)
- `BigDecimal unitPrice` (Shopee Price)
- `BigDecimal discountAmount`, `taxAmount`, `totalAmount`
- `FulfillmentStatus fulfillmentStatus`
- `BigDecimal shippedQty` (HHT physical picked qty; defaults to `quantity` upon `Create Order`, editable in `DRAFT`)
- `BigDecimal storePrice` (Hero store price for operator comparison)
- `@Nullable String imageResName` (optional local drawable key or category icon fallback)

### 4.3. `HhtPickingSession`
- `HhtPickingStatus hhtStatus` (`PENDING`, `DRAFT`, `SUSPEND_PICKING`, `COMPLETED`)
- `@Nullable String machineNumber` (e.g., `"0112HHT01"`)
- `@Nullable String cashierId` (e.g., `"168"`)
- `@Nullable String cashierName` (e.g., `"IVAN"`)
- `@Nullable String invoiceNo` (Kode Pengambilan, e.g., `"6LDN"`, populated on `Complete`)
- `@Nullable String cardNo` (Shopee Order No verified on `Complete`)

---

# 5. BUSINESS RULES, STATE MACHINE & EXPLICIT VALIDATION

Enforce ALL rules inside `domain/validator/` and `DummyOrderRepositoryImpl`. Never rely solely on disabling buttons in the UI.

1. **Device Configuration Precondition**:
   - `Machine Number` MUST match `^[0-9]{4}HHT[0-9]{2}$` (case-normalized to uppercase, e.g., `0112HHT01`).
   - `Cashier ID` MUST be non-blank alphanumeric/numeric (e.g., `168`); `Cashier Password` MUST be non-blank during setup.
   - Executing `createOrder(orderId)` without valid `DeviceConfig` MUST return `Result.error("Machine Number dan Cashier belum diatur. Lengkapi di Pengaturan HHT.")` and prompt direct navigation to `DeviceSettingsFragment`.

2. **Strict State Transitions**:
   - `PENDING` → `DRAFT` via `createOrder(orderId, deviceConfig)`: Attaches `machineNumber`, `cashierId`, `cashierName`, initializes each item's `shippedQty` equal to `quantity` (ordered qty) for fast confirmation.
   - `DRAFT` → `DRAFT` via `saveAsDraft(orderId, shippedQtyMap)`: Persists updated `shippedQty` values; keeps order editable.
   - `DRAFT` → `SUSPEND_PICKING` via `saveSuspendPicking(orderId, shippedQtyMap)`: Validates all `shippedQty` values (`>= 0` and `<= orderedQty`, and total shipped qty `> 0`); transitions `hhtStatus = SUSPEND_PICKING` and `fulfillmentStatus = READY_FOR_PICKUP`.
   - `SUSPEND_PICKING` → `DRAFT` via `revertToDraft(orderId)`: Re-enables editing of `shippedQty`.
   - `SUSPEND_PICKING` → `COMPLETED` via `completeOrder(orderId, invoiceNo, cardNo)`:
     - `invoiceNo` (Kode Pengambilan) MUST be non-blank (trimmed, uppercased).
     - `cardNo` MUST be non-blank AND MUST strictly equal `order.orderNumber` (case-insensitive trim match).
     - Sets `hhtStatus = COMPLETED`, `orderStatus = COMPLETED`, `fulfillmentStatus = FULFILLED`, `paymentStatus = PAID`, populates `completedAtIso` & `paidAtIso`.
   - `PENDING | DRAFT | SUSPEND_PICKING` → **Deleted** via `deleteOrder(orderId)`:
     - **CRITICAL GUARDRAIL**: Deletion is ONLY permitted when `order.orderStatus == OrderStatus.CANCELLED`.
     - If `order.orderStatus != OrderStatus.CANCELLED`, return explicit `Result.error("Order tidak dapat dihapus karena status di Shopee belum Cancelled.")` and display an alert dialog explaining why.
   - `COMPLETED` is strictly **terminal & read-only** (no edits, no revert, no delete).

3. **Quantity Validation (`OrderActionValidator`)**:
   - Reject negative numbers (`shippedQty < 0`).
   - Reject over-picking (`shippedQty > orderedQty`).
   - Reject non-numeric or blank input gracefully (restore previous valid integer or show inline error; never throw `NumberFormatException`).
   - If `shippedQty < orderedQty` on `Save (Ready)`, show a Poka-Yoke confirmation dialog warning that shipped qty is less than ordered qty before confirming `SUSPEND_PICKING`.

---

# 6. SCREEN SPECIFICATIONS & UI COPY (INDONESIAN RETAIL COPY)

1. **`LoginActivity`**:
   - Fields: `Store Code` (4 digits, default hint `0112`), `Username`, `Password` (password toggle).
   - CTA: `LOGIN` (`hero_navy`, 56dp). Footer: `Versi 1.0.0`.
   - Validation: Non-empty fields; Store Code must be exactly 4 numeric digits.

2. **`DashboardFragment`** (Top-level, Drawer):
   - Navy Profile & Device Banner (`22dp` radius): User initials circle, Full Name, Store (`0112 - Hero Kota Wisata`), Active HHT strip (`Machine: 0112HHT01 • Cashier: 168 - IVAN` or amber warning chip clickable to Settings).
   - 2x2 KPI Cards (`16dp` radius, `0dp` elevation, `1dp` border): `Pending`, `Draft`, `Suspend Picking`, `Completed`. Clicking any KPI card navigates directly to `ShopPickerListFragment` pre-filtered to that tab/status.
   - Section `"Pesanan Perlu Diproses"` (up to 3 pending/suspend orders) + Full-width CTA `"Buka Shop Picker"`.

3. **`ShopPickerListFragment`** (Top-level, Drawer):
   - Curved Navy Header (`Operasional Marketplace` / `Shop Picker`).
   - Material Tabs: `Pending (N)` | `Completed (N)`.
   - Context & Filter Card:
     - Active Machine Number & Cashier bar + `"Ubah"` link.
     - Search input (`"Scan / Cari Shopee Order No"`) + `"Reset"` button.
     - Exact-match scanner behavior: When user presses Enter / HHT Scan Done and query matches an exact `orderNumber`, immediately open `OrderDetailFragment` for that order.
     - Status Filter Chips (visible on Pending tab): `Semua`, `Pending`, `Draft`, `Suspend Picking`.
   - `SwipeRefreshLayout` + `RecyclerView` (`OrderListAdapter`) + clean Empty State view.

4. **`OrderDetailFragment`** (Detail, Back button):
   - Order Header Card: Order Number, HHT Status Pill, Shopee Status badge, Ordered Time, Total Items, Total Amount, Assigned Machine Number & Cashier.
   - Items List (`OrderItemAdapter`): Product placeholder/icon box (`bg_rack_icon` style), `ProductNameSnapshot`, `SKU: ... • Model: ...`, `Shopee Price` & `Store Price` (formatted `Rp`), `Ordered Qty`, and dynamic `Shipped Qty` (hidden in `PENDING`, interactive Hero Stepper `[-] [qty] [+]` in `DRAFT`, read-only badge in `SUSPEND_PICKING`/`COMPLETED`).
   - Sticky Bottom Action Panel (`bg_bottom_panel.xml`):
     - `PENDING`: `[Hapus]` (outlined red) | `[Create Order]` (`hero_navy`).
     - `DRAFT`: `[Save as Draft]` (outlined amber) | `[Save (Ready)]` (`hero_navy`), plus `[Hapus]` button/menu with confirmation.
     - `SUSPEND_PICKING`: Top row `[Revert to Draft]` (outlined amber) + `[Delete]` (outlined red); Bottom row full-width `[Complete Order]` (`hero_green`).
     - `COMPLETED`: Replaced by read-only `Ringkasan Penyelesaian` card (`Invoice No`, `Card No`, `Machine Number`, `Cashier`, `Waktu Selesai`).

5. **`CompleteOrderDialogFragment`**:
   - Modal dialog for handover verification.
   - Inputs: `Invoice No (Kode Pengambilan)` (auto-focus, uppercase) and `Card No (Shopee Order No)` (pre-filled with `order.orderNumber`, editable/scannable, validated for exact match).
   - Actions: `Batal` | `Konfirmasi Complete`.

6. **`OrderCompletionSuccessFragment`**:
   - `132dp` `hero_green_soft` circle with `"OK"` (`42sp Bold hero_green`).
   - Headline `"Order Selesai"`, subtitle `"Order telah dipindahkan ke daftar Completed."`.
   - Summary Card + full-width button `"Kembali ke Shop Picker"`.

7. **`DeviceSettingsFragment`** (Top-level, Drawer):
   - Curved Navy Header (`Pengaturan HHT`).
   - Card 1: `Machine Number` input (`xxxxHHTyy`), live format hint & store prefix helper.
   - Card 2: `Cashier ID` & `Cashier Password` (toggle), dummy lookup resolving ID `168` → `"IVAN"`, `102` → `"SITI RAHMA"`, or any valid ID → `"CASHIER #<ID>"`.
   - CTA: `"Simpan Konfigurasi"`.

8. **`ProfileFragment`** (Top-level, Drawer):
   - User avatar, name, store info, active device config summary, session badge (`Aktif`), Outlined Red `"Logout"` with confirmation dialog.

---

# 7. MANDATORY DUMMY SEED DATASET (`DummyOrderSeeder.java`)

Seed **9 realistic Hero Supermarket Shopee orders** covering every operational path and edge case:
1. `2608101UFFD2D7` — `PENDING`, Shopee `PROCESSED` — 1 item: `TELUR CURAH 15 BUTIR` (SKU `2670539`, Qty `3`, Shopee `Rp27.000`, Store `Rp25.000`).
2. `260716SXKXHDCJ` — `PENDING`, Shopee `PROCESSED` — 3 items: `ROSE BRAND GULA KRISTAL PUTIH 1KG`, `TROPICAL MINYAK GORENG 2L`, `SUSU UHT FULL CREAM 1L` (tests multi-item scrolling & subtotal).
3. `2608109CANCEL1` — `PENDING`, Shopee `CANCELLED` — 1 item: `BLUEBERRY CN 125GR` (tests **successful Delete** guardrail).
4. `260716T0S40GEQ` — `DRAFT`, Shopee `PROCESSED` — 2 items (1 item partially picked `shippedQty = 1` of `orderedQty = 2` to test partial warning & editing).
5. `2608118DRAFT02` — `DRAFT`, Shopee `PROCESSED` — 1 item: `SARI ROTI TAWAR KUPAS` (tests resuming draft).
6. `260716T0VQD09V` — `SUSPEND_PICKING`, Shopee `PROCESSED` — 2 items: `ROSE BRAND GULA KRISTAL PUTIH 1KG` & `TELUR CURAH 15 BUTIR` (tests **Complete Order** & **Revert to Draft**).
7. `2608117SUSP002` — `SUSPEND_PICKING`, Shopee `CANCELLED` — 1 item: `INDOMIE GORENG SPECIAL 5 PACK` (tests Delete allowed from `SUSPEND_PICKING` when Shopee cancelled).
8. `2608095COMP001` — `COMPLETED`, Shopee `COMPLETED` — `invoiceNo = "6LDN"`, `cardNo = "2608095COMP001"`, `machineNumber = "0112HHT01"`, `cashier = "168 - IVAN"`.
9. `2608094COMP002` — `COMPLETED`, Shopee `COMPLETED` — `invoiceNo = "9KMP"`, `cardNo = "2608094COMP002"`, 2 items.

Pre-seed default `DeviceConfig` as **unconfigured OR configurable**? Default to **pre-populated optional OR clean prompt**: Leave `DeviceConfig` empty on first fresh install ONLY if testing the guardrail, OR provide a 1-tap `"Gunakan Default (0112HHT01 / 168)"` convenience button on `DeviceSettingsFragment` while still enforcing the missing-config guardrail when empty. (Implement empty on first install + clear amber banner on Dashboard & Shop Picker + `"Isi Contoh Cepat"` helper ONLY in debug/dummy mode, or pre-seed after login? Better: start **unconfigured** on fresh install so the user immediately sees the real HHT onboarding guardrail, and allow saving in 2 seconds on `DeviceSettingsFragment`!).

---

# 8. EXECUTION PLAN (FOLLOW STRICTLY)

Before writing implementation code, execute these phases in strict order:

1. **Phase A — ARCHITECT**: Present the Gradle dependencies, module/package layout, navigation graph, state flow, and edge-case matrix. Wait for confirmation if modifying project structure.
2. **Phase B — CONTRACT**: Implement `res/values/colors.xml`, `themes.xml`, drawables (`bg_header_panel`, `bg_bottom_panel`, `bg_quantity`, `bg_chip_*`, `bg_card`), all `domain/model/*`, `domain/repository/*`, and `domain/validator/*` classes with JUnit unit tests for validators and state transitions.
3. **Phase C — DATA LAYER**: Implement `SessionPreferences`, `DummyOrderSeeder`, `DummyOrderRepositoryImpl`, `DummyAuthRepositoryImpl`, `DeviceConfigRepositoryImpl`, and `AppContainer`.
4. **Phase D — PRESENTATION LAYER**: Implement `LoginActivity`, `MainActivity` (Drawer + Toolbar), `DashboardFragment`, `DeviceSettingsFragment`, `ShopPickerListFragment`, `OrderDetailFragment`, `CompleteOrderDialogFragment`, `OrderCompletionSuccessFragment`, and `ProfileFragment`.
5. **Phase E — VERIFICATION**: Verify `./gradlew assembleDebug` and `./gradlew testDebugUnitTest` pass with zero errors, zero warnings on nullability/deprecation, and zero TODOs/placeholders.