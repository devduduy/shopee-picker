# Hero HHT Shop Picker (Android Native Java)

Aplikasi mobile Android Handheld Terminal (HHT) internal untuk operasional pemenuhan pesanan marketplace (**Shopee Instant**: GoSend Instant Prioritas, GrabExpress Instant, SPX Instant) di toko **Hero Supermarket**.

Dibangun menggunakan **Java Native Android**, **XML Layouts + ViewBinding**, **Material 3**, dan **Clean Architecture + MVVM** dengan standar visual **Hero Mobile Retail Design System**.

---

## Ringkasan Fase & Ruang Lingkup

- **Fase 1 (Implementasi Saat Ini — Interactive Prototype & Backend-Ready Contract)**:
  - Seluruh 7 alur layar operasional + modal verifikasi serah terima telah berfungsi end-to-end dengan data dummy stateful (`DummyOrderRepositoryImpl`) dan persistensi konfigurasi lokal (`SessionPreferences`).
  - Kontrak domain (`Order`, `OrderItem`, `OrderReturn`, `OrderRefund`, enum status) diselaraskan langsung dengan rancangan skema SQL Server ERP (`documentation/script_order.sql`) agar integrasi REST API pada Fase 2 cukup menukar implementasi repository di layer `data/` dan `di/AppContainer.java`.

---

## Alur Bisnis & State Machine

Siklus hidup pesanan di HHT mengikuti proses bisnis operasional Hero Supermarket:

```text
  [PENDING] ──(Create Order: wajib Machine No & Cashier aktif)──▶ [DRAFT]
      │                                                               │   ▲
      │ (Delete: wajib Shopee CANCELLED)                              │   │ (Revert to Draft)
      ▼                                                               ▼   │
  [DELETED] ◀──(Delete: wajib Shopee CANCELLED)──── [SUSPEND PICKING] ────┘
                                                          │
                                                          │ (Complete Order: Invoice No + Card No)
                                                          ▼
                                                     [COMPLETED] (PAID Transaction • Read-Only)
```

### Aturan & Guardrails Penting
1. **Prasyarat Terminal HHT**: `Create Order` diblokir apabila `Machine Number` (format regex `^[0-9]{4}HHT[0-9]{2}$`, contoh `0112HHT01`) dan `Cashier` belum diatur di layar **Pengaturan HHT**.
2. **Validasi Kuantiti (`Shipped Qty`)**:
   - Inisialisasi default `Shipped Qty = Ordered Qty` saat `Create Order`.
   - Di mode `DRAFT`, kuantiti dapat diubah melalui stepper `[-]` / `[+]`, input angka langsung, atau scan barcode/SKU (`+1`).
   - Nilai negatif (`< 0`), melebihi `Ordered Qty`, atau input non-numerik ditolak secara deterministik tanpa crash.
   - Jika ada item dengan `Shipped Qty < Ordered Qty` saat klik **Save (Ready)**, dialog konfirmasi *Poka-Yoke* menampilkan daftar item yang kurang sebelum pindah ke `SUSPEND_PICKING`.
3. **Shopee Cancel Guard pada Delete**: Aksi **Hapus** di status `PENDING`, `DRAFT`, maupun `SUSPEND_PICKING` ditolak oleh domain validator jika `OrderStatus != CANCELLED` di Shopee. Status `COMPLETED` bersifat terminal (*read-only* terkunci penuh).
4. **Verifikasi Serah Terima (`Complete Order`)**: Wajib mengisi `Invoice No` (Kode Pengambilan, contoh `6LDN`) dan memverifikasi `Card No` yang harus cocok persis (case-insensitive) dengan `OrderNumber` Shopee.

---

## Daftar Layar & Navigasi

| Layar | Kelas Utama | Peran |
|---|---|---|
| Login Gate | `LoginActivity`, `LoginViewModel` | Validasi Store Code (4 digit), Username, Password & sesi lokal |
| App Shell | `MainActivity`, `MainNavigator` | Single-Activity host, Toolbar Hero Navy, Navigation Drawer `286dp`, `WindowInsetsHelper` |
| Dashboard | `DashboardFragment`, `DashboardViewModel` | Banner profil & status HHT, 4 kartu KPI interaktif, daftar prioritas pesanan |
| Pengaturan HHT | `DeviceSettingsFragment`, `DeviceSettingsViewModel` | Konfigurasi `Machine Number` (`xxxxHHTyy`), lookup Cashier, quick-fill & reset shift |
| Daftar Pesanan | `ShopPickerListFragment`, `ShopPickerListViewModel` | Tab `Pending (N)` & `Completed (N)`, filter chip status, pencarian debounce, wedge scan, FAB Quick Scan |
| Detail & Picking | `OrderDetailFragment`, `OrderDetailViewModel`, `OrderItemAdapter` | Ringkasan order, Quick Scan produk (`+1`), stepper `Shipped Qty`, sticky bottom panel adaptif, audit retur/refund |
| Modal Serah Terima | `CompleteOrderDialogFragment` | Input `Invoice No` (Kode Pengambilan) & verifikasi `Card No` |
| Konfirmasi Selesai | `OrderCompletionSuccessFragment` | Layar sukses `OK` + ringkasan transaksi `PAID` |
| Profil & Sesi | `ProfileFragment`, `ProfileViewModel` | Informasi petugas, toko, status terminal aktif, dan Logout |

---

## Panduan Demo & Dataset Dummy (`DummyOrderSeeder`)

### Kredensial Demo
- **Login**: Store Code `0112` (4 digit angka), Username `admin.0112` (atau username non-kosong lain), Password minimal non-kosong (mis. `hero123`).
- **Pengaturan HHT**:
  - Aplikasi memulai dengan terminal belum dikonfigurasi untuk memperlihatkan *guardrail* onboarding.
  - Buka **Pengaturan HHT**, masukkan `0112HHT01` dan Cashier `168` (`IVAN`) atau `102` (`SITI RAHMA`) dengan password non-kosong — atau klik **Isi Contoh Cepat (`0112HHT01 / 168`)**.

### 9 Pesanan Seed Awal
1. `2608101UFFD2D7` — `PENDING` (Shopee `PROCESSED`) — `TELUR CURAH 15 BUTIR` (SKU `2670539`, Barcode `8991002670539`, Qty `3`).
2. `260716SXKXHDCJ` — `PENDING` (Shopee `PROCESSED`) — 3 item (`3052850` / `8992753052850`, `2819402` / `8998882819402`, `2049101` / `8991002049101`).
3. `2608109CANCEL1` — `PENDING` (Shopee `CANCELLED`) — uji **Hapus Order** sukses.
4. `260716T0S40GEQ` — `DRAFT` (Shopee `PROCESSED`) — 2 item (item pertama `1/2` untuk uji partial warning & scan SKU `3052850`).
5. `2608118DRAFT02` — `DRAFT` (Shopee `PROCESSED`) — 1 item (`SARI ROTI TAWAR KUPAS`).
6. `260716T0VQD09V` — `SUSPEND_PICKING` (Shopee `PROCESSED`) — uji **Revert to Draft** dan **Complete Order**.
7. `2608117SUSP002` — `SUSPEND_PICKING` (Shopee `CANCELLED`) — uji **Hapus Order** dari `SUSPEND_PICKING`.
8. `2608095COMP001` — `COMPLETED` (Shopee `COMPLETED`, `PAID`) — Invoice `6LDN`.
9. `2608094COMP002` — `COMPLETED` (Shopee `COMPLETED`, `PAID`) — Invoice `9KMP` + catatan audit `OrderReturn` & `OrderRefund`.

---

## Arsitektur & Struktur Paket

```text
app/src/main/java/com/hero/shoppicker/
├── HeroShopPickerApp.java          # Application entry point & AppContainer lifecycle
├── di/
│   └── AppContainer.java           # Manual DI + ViewModelProvider.Factory
├── domain/                         # Pure Java (zero android.* imports)
│   ├── model/                      # Order, OrderItem, OrderReturn, OrderRefund, HhtPickingSession, Enums, Result
│   ├── repository/                 # OrderRepository, AuthRepository, DeviceConfigRepository
│   └── validator/                  # DeviceConfigValidator, OrderActionValidator
├── data/
│   ├── local/                      # SessionPreferences (SharedPreferences)
│   ├── seed/                       # DummyOrderSeeder (9 realistic orders)
│   └── repository/                 # DummyOrderRepositoryImpl, DummyAuthRepositoryImpl, DeviceConfigRepositoryImpl
└── presentation/
    ├── common/                     # CurrencyFormatter, DateTimeFormatterUtil, StatusBadgeBinder, ScannerKeyHelper, WindowInsetsHelper, UiEvent
    ├── login/                      # LoginActivity, LoginViewModel
    ├── main/                       # MainActivity, MainNavigator
    ├── dashboard/                  # DashboardFragment, DashboardViewModel, PriorityOrderAdapter
    ├── picker/
    │   ├── list/                   # ShopPickerListFragment, ShopPickerListViewModel, OrderListAdapter, ShopPickerFilter
    │   ├── detail/                 # OrderDetailFragment, OrderDetailViewModel, OrderItemAdapter, CompleteOrderDialogFragment
    │   └── success/                # OrderCompletionSuccessFragment
    ├── settings/                   # DeviceSettingsFragment, DeviceSettingsViewModel
    └── profile/                    # ProfileFragment, ProfileViewModel
```

---

## Build & Pengujian

### Prasyarat Lingkungan
- JDK 17+ (dijalankan dengan JDK 21)
- Android SDK Platform `36.1` (`compileSdk`), `targetSdk 35`, `minSdk 26`
- Gradle Wrapper `9.5.0` & Android Gradle Plugin `9.3.0`
- Pastikan `local.properties` menunjuk ke lokasi Android SDK lokal (`sdk.dir=...`).

### Perintah Gradle (Windows PowerShell)
```powershell
# Build Debug APK
.\gradlew.bat assembleDebug

# Jalankan seluruh JUnit 4 unit tests
.\gradlew.bat testDebugUnitTest
```

Output APK debug dihasilkan di: `app/build/outputs/apk/debug/app-debug.apk`.

---

## Rujukan Dokumen (`documentation/`)

- `documentation/PRD_Hero_HHT_Shop_Picker_Android_v1.0.docx` — Spesifikasi produk, state machine, dan acceptance criteria.
- `documentation/agent_md_antigravity_engineering_spec_hero_hht_shop_picker.md` — Engineering contract & arsitektur.
- `documentation/PANDUAN_DESIGN_SYSTEM_DAN_UI_UX_ANDROID.md` — Standar warna, tipografi, radius, zero-elevation, dan ergonomi HHT Hero Supermarket.
- `documentation/User Guide Penjualan Shopee dengan HHT Shop Picker-ver01.docx` — Alur bisnis operasional eksisting.
- `documentation/script_order.sql` — Skema SQL Server ERP (`[sales].[Orders]`, `[sales].[OrderItems]`, `[sales].[OrderReturns]`, `[sales].[OrderRefunds]`).
