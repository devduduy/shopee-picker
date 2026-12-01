# AGENT.md — Hero HHT Shop Picker Engineering Guidance

Dokumen ini adalah pedoman teknis utama (*engineering contract*) bagi AI coding agent dan developer yang mengembangkan, memelihara, atau mengintegrasikan **Hero HHT Shop Picker** ke backend ERP pada Fase 2.

---

## 1. Non-Negotiable Architecture & Tech Stack Guardrails

1. **100% Native Android Java**:
   - Seluruh kode sumber aplikasi wajib ditulis dalam **Java** (`JavaVersion.VERSION_17`), **XML Layouts**, **ViewBinding**, dan **Material 3** (`com.google.android.material:material:1.13.0`).
   - Dilarang menambahkan file `.kt` atau dependency Jetpack Compose tanpa persetujuan eksplisit.
   - `minSdk = 26`, `targetSdk = 35`, `compileSdk = 36.1`.
2. **Clean Architecture Strict Boundaries**:
   - `domain/` (`com.hero.shoppicker.domain.*`) **DILARANG** mengimpor package `android.*` atau `androidx.*`. Layer domain harus tetap 100% pure Java agar validator dan state machine dapat diuji di JVM standar.
   - `presentation/` hanya berkomunikasi dengan `domain/repository/*` dan `domain/validator/*` melalui `ViewModel`. Fragment/Activity dilarang memodifikasi data mentah secara langsung.
   - Gunakan manual DI via `AppContainer` (`HeroShopPickerApp.java`) + `ViewModelProvider.Factory`. Jangan menambahkan Hilt/Dagger boilerplate.
3. **Immutability & Financial Precision**:
   - Semua nilai uang dan kuantiti (`quantity`, `shippedQty`, `unitPrice`, `storePrice`, `subtotalAmount`, `discountAmount`, `shippingAmount`, `taxAmount`, `totalAmount`) **WAJIB** menggunakan `java.math.BigDecimal`. Dilarang memakai `double` atau `float`.
   - Model domain (`Order`, `OrderItem`, `HhtPickingSession`, `OrderReturn`, `OrderRefund`, `UserSession`, `DeviceConfig`) bersifat **immutable** (`final` fields, unmodifiable lists, `toBuilder()` / `withX(...)`).
4. **Zero AI Slop & Zero Silent Failures**:
   - Tidak boleh ada `TODO`, `FIXME`, stub kosong, atau catch block yang menelan exception secara diam-diam.
   - Seluruh aksi mutasi mengembalikan `Result<T>` dengan pesan error operasional berbahasa Indonesia yang jelas.

---

## 2. Business Rules & Domain Single Source of Truth

Seluruh aturan bisnis wajib ditegakkan di `domain/validator/` dan diimplementasikan di `OrderRepository` (bukan hanya disable tombol di XML):

1. **Terminal & Cashier Precondition (`DeviceConfigValidator`)**:
   - `Machine Number` dinormalisasi uppercase dan wajib cocok regex `^[0-9]{4}HHT[0-9]{2}$` (contoh: `0112HHT01`).
   - `Cashier ID` wajib non-blank alfanumerik (`^[A-Za-z0-9]{1,20}$`); `Cashier Password` wajib non-blank saat penyimpanan.
   - `OrderRepository.createOrder(...)` wajib menolak order bila `DeviceConfig` null/tidak lengkap.
2. **State Machine (`OrderActionValidator` & `DummyOrderRepositoryImpl`)**:
   - `PENDING` → `DRAFT`: `createOrder(orderId, deviceConfig)` mengikat `machineNumber`, `cashierId`, `cashierName`, dan menginisialisasi `shippedQty = quantity` per item.
   - `DRAFT` → `DRAFT`: `saveAsDraft(orderId, shippedQtyMap)` memvalidasi `0 <= shippedQty <= orderedQty`.
   - `DRAFT` → `SUSPEND_PICKING`: `saveSuspendPicking(orderId, shippedQtyMap)` mewajibkan total `shippedQty > 0`; bila ada item dengan `shippedQty < orderedQty`, UI menampilkan dialog konfirmasi *Poka-Yoke* terlebih dahulu (`OrderDetailViewModel.requestSaveReady()`).
   - `SUSPEND_PICKING` → `DRAFT`: `revertToDraft(orderId)` mengembalikan status ke `DRAFT`.
   - `SUSPEND_PICKING` → `COMPLETED`: `completeOrder(orderId, invoiceNo, cardNo)` mewajibkan `invoiceNo` non-blank (uppercase) dan `cardNo` cocok persis (case-insensitive) dengan `order.getOrderNumber()`. Mengatur `orderStatus = COMPLETED`, `fulfillmentStatus = FULFILLED`, `paymentStatus = PAID`, serta mengisi `paidAtIso` dan `completedAtIso`.
   - **Marketplace Cancel Guard (`deleteOrder`)**: Penghapusan dari `PENDING`, `DRAFT`, atau `SUSPEND_PICKING` **HANYA** diizinkan apabila `order.getOrderStatus() == OrderStatus.CANCELLED`. Order `COMPLETED` bersifat terminal dan tidak dapat diedit maupun dihapus.

---

## 3. Hero Retail Design System & HHT Ergonomics Contract

1. **Color Tokens (`app/src/main/res/values/colors.xml`)**:
   - Pertahankan warna resmi: `hero_navy` (`#021541`), `hero_red` (`#E41F25`), `hero_green` (`#0BA36D`), `hero_blue` (`#304474`), `hero_amber` (`#B86900`), `hero_neutral` (`#686A73`), `hero_surface` (`#FBF8FD`).
   - Gunakan `StatusBadgeBinder` sebagai pusat pewarnaan badge dan stroke kartu; jangan menduplikasi logika warna di Adapter/Fragment.
2. **Zero Elevation & Corner Radii**:
   - Semua `MaterialCardView` menggunakan `app:cardElevation="0dp"` dan `app:strokeWidth="1dp"` (`Widget.Hero.Card`) untuk rendering stabil 60fps di perangkat HHT.
   - Patuhi radius desain: `4dp` (`bg_quantity`), `6dp` (tombol Login), `12dp` (item card), `14dp` (CTA & icon container), `16–22dp` (KPI & banner dashboard), `24dp` (`bg_header_panel` & `bg_bottom_panel`), `100dp` (chip pill).
3. **Touch Targets, Wedge Scanner & Android 15 Insets**:
   - Tombol CTA utama minimal tinggi `52dp–56dp`. Stepper `[-]` / `[+]` minimal `44dp x 40dp` dengan input angka langsung `selectAllOnFocus="true"`.
   - Semua input scan (`etSearchOrder`, `etQuickScanOrderNo`, `etScanProduct`, `etCardNo`) wajib memakai `ScannerKeyHelper.attachScanSubmitListener(...)` agar `KEYCODE_ENTER` hardware wedge scanner terpicu tepat sekali (`ACTION_UP`) tanpa double-fire.
   - Semua `RecyclerView` wajib memakai `ListAdapter` + `DiffUtil` (jangan memanggil `notifyDataSetChanged()`).
   - Edge-to-edge Android 15+ (`targetSdk 35`) dikelola secara terpusat melalui `WindowInsetsHelper` di `LoginActivity` dan `MainActivity`.

---

## 4. Phase 2 Backend & Offline-First Integration Playbook

Saat berpindah dari Fase 1 (Dummy) ke Fase 2 (Live ERP SQL Server):

1. **Tambahkan Remote & Room DataSource di `data/`**:
   - Implementasikan `RemoteOrderRepositoryImpl` (Retrofit 2 + OkHttp Auth Interceptor + Room cache/outbox draft) yang tetap mengimplementasikan `com.hero.shoppicker.domain.repository.OrderRepository`.
   - Petakan DTO JSON REST API secara eksplisit ke domain model menggunakan kolom `[sales].[Orders]`, `[sales].[OrderItems]`, `[sales].[OrderReturns]`, dan `[sales].[OrderRefunds]` (`documentation/script_order.sql`), termasuk token konkurensi `rowVersion`.
2. **Swap Wiring di Satu Tempat (`di/AppContainer.java`)**:
   - Ganti instansiasi `DummyOrderRepositoryImpl` dan `DummyAuthRepositoryImpl` di `AppContainer` dengan implementasi production.
   - Jika endpoint backend bersifat asinkron, pertahankan kontrak atau tambahkan callback/executor pada repository tanpa mengubah logika bisnis di `domain/validator/` maupun UI di `presentation/`.
3. **Konfigurasi Build & Dependensi**:
   - Versi library dikelola terpusat di `gradle/libs.versions.toml`.
   - Jangan mengubah `applicationId`, `namespace` (`com.hero.shoppicker`), atau struktur package utama tanpa pembaruan menyeluruh di `AndroidManifest.xml` dan test suite.

---

## 5. Verification Checklist (Wajib Sebelum Selesai Tugas)

Setiap perubahan kode wajib lulus pemeriksaan berikut:

```powershell
# 1. Pastikan domain/ bebas import android.* dan tidak ada TODO/FIXME
Select-String -Path "app\src\main\java\com\hero\shoppicker\domain\**\*.java" -Pattern "import android\."
Select-String -Path "app\src\**\*.java","app\src\**\*.xml" -Pattern "TODO|FIXME|NotImplementedError"

# 2. Build APK debug dan jalankan seluruh unit test
.\gradlew.bat assembleDebug testDebugUnitTest
```

Suite unit test saat ini mencakup (`app/src/test/java/com/hero/shoppicker/`):
- `domain/validator/DeviceConfigValidatorTest.java`
- `domain/validator/OrderActionValidatorTest.java`
- `data/repository/DummyOrderRepositoryImplTest.java`
- `presentation/common/FormattersTest.java`
- `presentation/picker/detail/OrderDetailViewModelTest.java`
- `presentation/picker/list/ShopPickerListViewModelTest.java`
