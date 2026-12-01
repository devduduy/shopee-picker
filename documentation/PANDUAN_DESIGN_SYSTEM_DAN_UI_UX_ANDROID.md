# Panduan Desain UI/UX & Design System Mobile Android (Hero Stock Take)

Dokumen ini merupakan **acuan resmi (source of truth)** tampilan UI/UX, sistem warna (*coloring*), tipografi, komponen, serta pola interaksi operasional untuk aplikasi mobile Android berbasis Handheld Terminal (HHT) maupun smartphone Android ritel. Dokumen ini disusun sebagai panduan standar untuk membangun aplikasi mobile baru di proyek-proyek berikutnya.

---

## 1. Filosofi Desain Mobile Ritel & Ergonomi HHT

Aplikasi mobile pada lingkungan operasional ritel (supermarket, hypermarket, gudang) memiliki karakteristik yang sangat berbeda dari aplikasi konsumen (*consumer app*). Fokus utamanya adalah **kecepatan, presisi, minim distraksi, dan ketahanan terhadap lingkungan kerja intensif**.

### Prinsip Utama:
1. **Zero-Friction Scanning**:
   - Operator toko melakukan ratusan hingga ribuan kali pemindaian barcode per shift.
   - Fokus input barcode harus selalu kembali secara otomatis (*auto-refocus*) setelah aksi selesai.
   - Mendukung integrasi *hardware wedge scanner* (laser HHT Zebra, Honeywell, Newland, Urovo) maupun input manual.
2. **Kontras & Keterbacaan Tinggi di Lorong Toko**:
   - Area rak toko sering kali memiliki pencahayaan bervariasi (lorong dingin, gudang belakang, rak display).
   - Menggunakan warna dasar putih dan latar abu-abu sangat muda (*Hero Surface*) dipadukan dengan teks navy/hitam pekat untuk memaksimalkan kontras teks.
3. **Ergonomi Satu Tangan (*One-Thumb Touch Targets*)**:
   - Tombol utama diletakkan di area bawah (*thumb zone*).
   - Area sentuh tombol (*touch target*) minimal berukuran 44–48 dp.
   - Penyesuaian kuantiti fisik dilengkapi stepper (+ / -) yang besar serta input angka langsung.
4. **Desain Bersih & Non-AI Generated Look**:
   - Mengikuti identitas merek resmi: **Hero Navy** sebagai struktur dan penegasan hierarki, **Hero Red** sebagai aksen tindakan utama/kritis, dan **Hero Green** sebagai indikator keberhasilan/status valid.
   - Menghindari gradien berlebihan atau efek visual berat yang memperlambat rendering pada perangkat HHT berspesifikasi rendah.

---

## 2. Token Warna & Palet Desain (*Coloring System*)

Definisi token warna resmi yang dideklarasikan pada `res/values/colors.xml`:

| Nama Token | Nilai Hex | Peran & Penggunaan |
|---|---|---|
| `hero_navy` | `#021541` | **Warna Brand Primer**: Toolbar atas, tombol submit/login utama, teks judul besar, badge teks aktif. |
| `hero_navy_container` | `#1A2B56` | Varian navy yang lebih terang untuk kontainer atau aksen sekunder. |
| `hero_red` | `#E41F25` | **Warna Brand Aksen**: Tombol aksi scan ("Simpan item"), tombol hapus, badge error/batal, border logout. |
| `hero_red_soft` | `#FFF0F1` | Background chip/badge error, status gagal, notifikasi warning lembut. |
| `hero_green` | `#0BA36D` | **Warna Status Sukses**: Badge validasi item ("SIAP"/"VALID"), teks kuantiti printed, badge SUBMITTED. |
| `hero_green_soft` | `#E1F6EF` | Background chip status sukses, badge rack tersubmit, avatar checklist sukses. |
| `hero_blue` | `#304474` | **Warna Informasi / Jadwal**: Teks status OPEN, teks status PRINTED pada kartu rack. |
| `hero_blue_soft` | `#EEF2FF` | Background chip informasi, status rack terkunci print, chip tipe STOCK_ALL. |
| `hero_amber` | `#B86900` | **Warna Peringatan / Draft**: Status draft lokal, jadwal PARTIAL, rack sedang dalam pengerjaan. |
| `hero_amber_soft` | `#FFF6E5` | Background chip draft lokal, indikator item belum tersinkronisasi. |
| `hero_neutral` | `#686A73` | Teks netral, status belum scan, label sekunder yang pasif. |
| `hero_neutral_soft` | `#F0F1F4` | Background chip pasif/belum tersentuh, background badge kosong. |
| `hero_surface` | `#FBF8FD` | **Latar Belakang Layar Utama**: Memberikan kenyamanan visual, tidak silau dibanding putih murni. |
| `hero_surface_low` | `#F5F3F7` | Latar belakang kontainer bertingkat rendah, track progress bar pasif. |
| `hero_outline` | `#C5C6D0` | Garis tepi (*border/stroke*) kartu default, outline input text saat idle. |
| `hero_text` | `#1B1B1F` | **Teks Utama**: Judul kartu, deskripsi produk, teks yang membutuhkan tingkat keterbacaan tinggi. |
| `hero_text_muted` | `#5C5D66` | **Teks Sekunder**: Barcode, PLU, subtitle, label stat, placeholder, info bantuan. |
| `white` | `#FFFFFF` | Latar belakang kartu (*card background*), panel bottom sheet, teks di atas tombol navy/merah. |
| `transparent` | `#00000000` | Latar belakang transparan untuk input text di dalam stepper box. |

### Semantic Color Matrix (Status Operasional)

```
+-----------------------------------------------------------------------------------+
| Kondisi / Status        | Warna Teks / Ikon   | Background Chip     | Border Kartu |
+-------------------------+---------------------+---------------------+--------------+
| VALID / SUBMITTED       | #0BA36D (Green)     | #E1F6EF (GreenSoft) | #0BA36D      |
| DRAFT LOKAL / PARTIAL   | #B86900 (Amber)     | #FFF6E5 (AmberSoft) | #B86900      |
| PRINTED / LOCKED        | #304474 (Blue)      | #EEF2FF (BlueSoft)  | #304474      |
| EMPTY / BELUM SCAN      | #686A73 (Neutral)   | #F0F1F4 (NeutSoft)  | #C5C6D0      |
| ERROR / REJECTED        | #E41F25 (Red)       | #FFF0F1 (RedSoft)   | #E41F25      |
+-------------------------+---------------------+---------------------+--------------+
```

---

## 3. Tipografi & Hierarki Skala Teks

Menggunakan font bawaan Android (*System Default / Roboto*) dengan pengelompokan ketebalan (*font weight*) yang tegas antara **Bold** dan **Normal**:

| Kategori Tipe | Ukuran | Bobot (*Weight*) | Warna Default | Contoh Penerapan |
|---|---|---|---|---|
| **Display / Metric XL** | `42sp` | Bold | `hero_green` | Ikon status besar "OK" pada halaman sukses submit. |
| **Headline H1** | `28sp` | Bold | `hero_navy` / `white` | Header halaman ("Schedule Aktif", "Rack List", "Login Title"). |
| **Metric Large** | `26sp` | Bold | `hero_navy` / `hero_green` / `hero_red` | Angka metrik pada kartu dashboard (Rack tersubmit, Printed, Draft). |
| **Display Stepper** | `22sp` | Bold | `hero_navy` | Angka kuantiti fisik pada field stepper scan produk. |
| **Section Title H2** | `20sp` | Bold | `hero_text` | Judul bagian ("Rack tersedia", "Schedule tersedia"). |
| **Quantity Item** | `20sp` | Bold | `hero_navy` | Angka kuantiti per item pada riwayat daftar scan ("x12"). |
| **Card Title H3** | `18sp` | Bold | `hero_navy` | Nomor jadwal pada kartu, nama user di header dashboard, toolbar title. |
| **Body Title** | `16sp` | Bold | `hero_navy` / `hero_text` | Nama rack pada kartu, judul ringkasan modal, teks tombol submit. |
| **Body Text** | `15sp` | Normal / Bold | `hero_text` | Deskripsi item scan, alamat jadwal, deskripsi produk, teks drawer item. |
| **Subtext / Input** | `14sp` | Normal / Bold | `hero_text_muted` | Placeholder input, tanggal operasional, meta subtitle header. |
| **Caption / Meta** | `13sp` | Normal / Bold | `hero_text_muted` | Kode toko, barcode/PLU pada list item, subtitle kartu jadwal. |
| **Badge Standard** | `12sp` | Bold | Disesuaikan | Teks chip filter ("Semua", "Open"), label metrik ("Rack tersubmit"). |
| **Micro Badge** | `11sp` | Bold | Disesuaikan | Badge "SIAP"/"VALID", label header "SCAN PRODUK", badge "Terbaru". |
| **Micro Tag** | `10sp` | Bold | Disesuaikan | Label status kartu rack ("PRINTED", "SUBMITTED"), header box stat item. |

---

## 4. Sistem Bentuk (*Shapes*), Radius, & Border

Semua elemen UI menggunakan kartu datar (*flat elevation*) yang dipertegas oleh radius sudut dan garis tepi (*stroke*).

### Radius Matrix:
- **Radius Kecil (4dp – 6dp)**:
  - `bg_quantity.xml`: `4dp` (kotak stepper kuantiti).
  - Tombol Login: `6dp` (MaterialButton corner radius).
- **Radius Sedang (8dp – 14dp)**:
  - `bg_card.xml`: `8dp` (kartu ringkasan modal atau card sekunder).
  - Kartu List Item (`item_rack`, `item_schedule`, `item_scan_draft`): `12dp`.
  - Tombol aksi stepper (+ / -): `12dp` dengan stroke `#D7DBE7`.
  - Icon Rack Box: `14dp` (`bg_rack_icon.xml`, background `#EEF1FA`).
  - Tombol "Simpan item": `14dp`.
- **Radius Besar (16dp – 24dp)**:
  - Kartu Dashboard & Carousel Schedule: `16dp` – `18dp`.
  - Kartu Header Profile di Dashboard: `22dp`.
  - Header Navigasi Melengkung (`bg_header_panel.xml`): Bottom-left `24dp`, Bottom-right `24dp`.
  - Bottom Action Panel (`bg_bottom_panel.xml`): Top-left `24dp`, Top-right `24dp`.
- **Pill / Capsule (100dp – 999dp)**:
  - Status Chip & Badge: `100dp` (`bg_chip_green.xml`, `bg_scan_item_badge.xml`).
  - Carousel Indicator Dots: Lingkaran penuh (8dp x 8dp pada dot inaktif, 22dp x 8dp pada dot aktif).

### Border & Stroke Rules:
- Tebal border standar: **`1dp`**.
- Warna border kartu standar: `#E0E3EC` atau `#E2E4EC`.
- Warna border saat fokus atau aktif: Mengikuti status semantic (misal: `#0BA36D` untuk status hijau, `#304474` untuk status biru).
- **Tanpa bayangan berat (*Zero Elevation*)**: Semua kartu menggunakan `app:cardElevation="0dp"` untuk mencegah lag rendering pada perangkat industri.

---

## 5. Arsitektur Navigasi & Shell Aplikasi (*App Shell*)

Aplikasi menggunakan pola **Single Activity Multiple Fragments** dengan kontainer `FragmentContainerView` di dalam `DrawerLayout`.

```
                    +--------------------------------+
                    |          MainActivity          |
                    +--------------------------------+
                                   |
           +-----------------------+-----------------------+
           |                                               |
+---------------------+                         +---------------------+
|    Custom Toolbar   |                         |  Navigation Drawer  |
| (Title, Nav, Logo)  |                         |  (286dp Side Sheet) |
+---------------------+                         +---------------------+
           |                                               |
           +-----------------------+-----------------------+
                                   |
    +-------------------------------------------------------------+
    |                     Fragment Container                      |
    +-------------------------------------------------------------+
    | 1. DashboardFragment        (Top-Level / Home)              |
    | 2. ScheduleListFragment     (Top-Level / Schedule)          |
    | 3. RackListFragment         (Detail Level / Sub-Schedule)   |
    | 4. ScannerFragment          (Operational Level / Per Rack)  |
    | 5. SubmissionSuccessFragment(Result Level)                  |
    | 6. ProfileFragment          (Top-Level / Profile)           |
    +-------------------------------------------------------------+
```

### Toolbar Behavior:
1. **Top-Level Screen** (Dashboard, Schedule List, Profile):
   - Ikon kiri: Hamburger menu (`ic_menu`).
   - Aksi: Membuka Navigation Drawer (`drawerLayout.openDrawer(GravityCompat.START)`).
   - Logo Pavilion Hero ditampilkan di sebelah kanan toolbar.
2. **Detail / Workflow Screen** (Rack List, Scanner, Submission Success):
   - Ikon kiri: Panah kembali (`ic_arrow_back`).
   - Aksi: Kembali ke layar sebelumnya via Android BackDispatcher (`popBackStack()`).
   - Judul toolbar berganti menjadi judul konteks (misal: Kode Rack "RCK-AA-001" atau "Rack List").

### Navigation Drawer Specifications:
- Lebar: `286dp`, menempel di sisi kiri (`android:layout_gravity="start"`).
- Background: `#FFFFFF`.
- Header Drawer: Logo Hero Pavilion + Teks "HERO - Stock Take System".
- Divider pemisah: `1dp`, warna `#E2E4EC`.
- Item Menu: Tinggi `54dp`, ikon 24dp di kiri, teks 15sp Bold, sudut melengkung pada state terpilih (`bg_drawer_item_selected`).

---

## 6. Spesifikasi Layar demi Layar (*Screen-by-Screen Specification*)

### 6.1. Login Screen (`LoginActivity.java` & `activity_login.xml`)
Layar gerbang otentikasi petugas.

- **Header Visual**:
  - Logo Hero horizontal (`hero_logo_screen.png`, lebar 220dp, tinggi 56dp).
  - Headline: "Hero Stock Take System" (28sp Bold, warna `hero_navy`).
  - Subtitle: "Authorized personnel only." (14sp, `hero_text_muted`).
- **Form Fields**:
  - Username: `TextInputLayout.OutlinedBox`, iconless, minHeight 56dp, radius standar.
  - Password: `TextInputLayout.OutlinedBox`, `app:endIconMode="password_toggle"`.
- **Tombol Aksi**:
  - "LOGIN" (MaterialButton, tinggi 56dp, background `hero_navy`, radius 6dp, teks 16sp Bold).
- **Footer**:
  - Label versi dinamis: "versi X.Y.Z" di bagian bawah layar.

---

### 6.2. Dashboard Screen (`DashboardFragment.java` & `fragment_dashboard.xml`)
Pusat kontrol operasional harian petugas.

- **Profile Banner Card**:
  - Background: `hero_navy`, radius 22dp, padding 18dp.
  - Lingkaran Inisial Nama: 54dp x 54dp, latar putih, teks inisial navy (18sp Bold).
  - Teks: Nama lengkap (18sp Bold Putih) dan Role/Akses (13sp `#DDE5FF`).
- **Schedule Carousel**:
  - Horizontal RecyclerView dengan `PagerSnapHelper` untuk *snap-to-page*.
  - Menampilkan ringkasan jadwal aktif lokasi user.
  - Kartu Jadwal Carousel:
    - Status chip di pojok kanan atas ("OPEN", "IN PROGRESS").
    - Nomor Jadwal (22sp Bold `hero_navy`), Nama Jadwal.
    - Progress Bar horizontal (tinggi 8dp, tint `hero_green`).
  - Dot Indicators: Indikator halaman carousel aktif (panjang 22dp) dan inaktif (lingkaran 8dp).
- **Stat Cards (3 Kolom Ringkas)**:
  - 3 kartu sejajar (tinggi 112dp, background putih, radius 16dp, border `#E0E3EC`).
  - Kolom 1: **Rack Tersubmit** (Angka 26sp Bold `hero_navy`).
  - Kolom 2: **Rack Printed** (Angka 26sp Bold `hero_green`).
  - Kolom 3: **Draft Lokal** (Angka 26sp Bold `hero_red`).
- **Tombol Navigasi Cepat**:
  - "Lihat semua schedule" (tinggi 56dp, background `hero_navy`, radius 14dp).

---

### 6.3. Schedule List Screen (`ScheduleListFragment.java` & `fragment_schedule_list.xml`)
Daftar seluruh jadwal stock take yang ditugaskan ke lokasi toko petugas.

- **Curved Header Panel**:
  - Tinggi 110dp, background `hero_navy`, rounded bottom corners 24dp.
  - Label atas: "OPERASIONAL HARI INI" (12sp Bold, letterSpacing 0.08, warna `#B8C4E8`).
  - Judul: "Schedule Aktif" (28sp Bold Putih).
  - Subtitle: Keterangan lokasi user login.
- **Pencarian & Filter Cepat**:
  - Search Input: OutlinedBox, tinggi 52dp, hint "Cari schedule, toko, tipe, status".
  - ChipGroup Filter Single-Select:
    - `Semua` (Default checked).
    - `Open`.
    - `In Progress`.
    - `Partial`.
- **Kartu Jadwal (`item_schedule.xml`)**:
  - Nomor Jadwal (16sp Bold Navy) + Badge Status Pill di kanan.
  - Judul Jadwal (15sp Bold Hero Text).
  - Nama Toko & Kode Toko (13sp Muted).
  - Tanggal Operasional & Jam Pelaksanaan (13sp Bold).
  - Chip Tipe Jadwal (ALL = Blue soft, PARTIAL = Amber soft) + Ringkasan Kategori.
  - Progress Bar horizontal (tinggi 7dp) + Keterangan progress ("68% - 15 / 22 rack selesai").
  - Tombol Kartu: "Mulai stock take" (jika 0%) atau "Lihat rack list" (jika > 0%).

---

### 6.4. Rack List Screen (`RackListFragment.java` & `fragment_rack_list.xml`)
Daftar rak fisik di toko dalam lingkup jadwal yang dipilih.

- **Header Navy**: Menampilkan nomor schedule dan jumlah rak.
- **Search & Filter**:
  - Search Input: Mencari nomor rack atau nama rack, serta mendukung pencarian barcode/PLU.
  - ChipGroup Filter:
    - `Semua`
    - `Belum scan` (Rack kosong)
    - `Submitted` (Sudah dikirim ke backend)
    - `Printed` (Sudah dicetak laporan dan terkunci)
- **Kartu Rak (`item_rack.xml`)**:
  - **Avatar Rak**: Kotak 44dp x 44dp, radius 14dp, warna `#EEF1FA`, teks 2 huruf inisial rak (misal: "A1").
  - **Nama & Kode Rak**: "Rack A1 - Fresh Produce" (16sp Bold), kode "RCK-FF-101" (12sp Muted).
  - **Status Badge**:
    - `PRINTED` (Teks Biru, Background Biru Soft).
    - `SUDAH SUBMIT` (Teks Hijau, Background Hijau Soft).
    - `DRAFT LOKAL` (Teks Amber, Background Amber Soft).
    - `BELUM SCAN` (Teks Netral, Background Netral Soft).
  - **Statistik Box Ganda**:
    - Box Kiri: "ITEM TERSCAN" (Angka 19sp Bold Navy).
    - Box Kanan: "TOTAL QTY" (Angka 19sp Bold Navy).
  - **Footer Aksi Kartu**:
    - Jika belum print: Teks link "Lanjut scan" atau "Mulai scan" disertai chevron icon (`ic_chevron_right`).
    - Jika sudah print: Teks keterangan "Terkunci print, mode lihat item" (tanpa tombol edit/scan).

---

### 6.5. Scanner Screen (`ScannerFragment.java` & `fragment_scanner.xml`)
Layar paling kritikal dalam aplikasi; digunakan saat operator memindai barang di depan rak fisik.

```
+-------------------------------------------------------+
| <--  RCK-FF-001                      [Pavilion Logo]  | -> Toolbar 58dp
+-------------------------------------------------------+
|  +-------------------------------------------------+  |
|  | SCAN PRODUK                              [SIAP] |  | -> Scan Form Card
|  | Apel Fuji Premium 500g                          |  |    (Radius 12dp)
|  | [ 8990123456789                      (x) ]      |  |
|  |                                                 |  |
|  | Jumlah fisik:                                   |  |
|  | [-]  [               1               ]  [+]     |  | -> Stepper Box
|  | [             SIMPAN ITEM             ]         |  | -> Red Button
|  +-------------------------------------------------+  |
|                                                       |
|  Item terscan (Data terbaru di atas)  [3 item | Qty 16]
|                                                       |
|  +-------------------------------------------------+  |
|  | Susu UHT Full Cream 1L                 [Terbaru]|  | -> Item Card
|  | 8991002341 - PLU 20491                          |  |    (Draft)
|  | [DRAFT LOKAL]                               x12 |  |
|  | [Edit qty]  [Hapus]                             |  |
|  +-------------------------------------------------+  |
|  | Sari Roti Tawar Kupas                           |  |
|  | 8992001923 - PLU 10423                          |  |
|  | [SUBMITTED]                                  x4 |  |
|  +-------------------------------------------------+  |
|                                                       |
+-------------------------------------------------------+
| [                     SUBMIT                      ]   | -> Sticky Bottom Panel
+-------------------------------------------------------+
```

#### Komponen Form Scan:
1. **Header Item**:
   - Label mikro: "SCAN PRODUK" (11sp Bold Muted).
   - Nama Produk: Ditampilkan dinamis setelah lookup berhasil (15sp Bold Navy).
   - Badge Status Lookup:
     - `SIAP` (Hijau soft): Form siap menerima input barcode.
     - `MENUNGGU` (Abu-abu): Menunggu digit barcode lengkap (minimal 4 karakter).
     - `Lookup`: Sedang melakukan query ke server.
     - `Valid` (Hijau): Item terdaftar di Master Data.
     - `Not Found` (Merah): Barcode tidak ditemukan.
2. **Input Barcode / PLU**:
   - `TextInputLayout.OutlinedBox` dengan radius 14dp.
   - `app:endIconMode="clear_text"`: Tombol silang untuk membersihkan barcode dengan sekali sentuh.
   - InputType: `number` (numeric keypad).
   - Auto debounce 250ms untuk pencarian produk otomatis.
3. **Quantity Stepper Box**:
   - Kontainer tinggi 38dp, background `#F5F3F7`, stroke `#C5C6D0`, radius 4dp.
   - Tombol Minus (`35dp x 30dp`, latar putih melengkung, ikon minus navy).
   - Input Angka Langsung: Teks 22sp Bold Navy, center, select-all on focus.
   - Tombol Plus (`35dp x 30dp`, latar putih melengkung, ikon plus navy).
4. **Tombol "Simpan Item"**:
   - Background: `hero_red`, radius 14dp, tinggi 42dp, teks putih tebal.
   - Menyimpan item ke Room SQLite lokal secara instan dan mereset form ke kuantiti 1.
5. **Daftar Item Terscan (RecyclerView)**:
   - Urutan: **Data terbaru selalu muncul di paling atas** (`scrollToPosition(0)`).
   - Item paling atas mendapatkan chip badge "Terbaru" berwarna `hero_navy`.
   - Chip Status: `DRAFT LOKAL` (Amber) vs `SUBMITTED` (Hijau).
   - Tombol Aksi per Item: "Edit qty" dan "Hapus" (hanya muncul pada item berstatus draft lokal yang belum submit).
6. **Bottom Action Panel**:
   - Floating panel di bawah layar dengan latar putih dan radius atas 24dp.
   - Tombol **Submit** (MaterialButton, tinggi 54dp, background `hero_navy`, radius 16dp).
   - Membuka dialog konfirmasi yang menampilkan total baris dan total kuantiti sebelum data dikirim ke API backend.

---

### 6.6. Submission Success Screen (`SubmissionSuccessFragment.java` & `fragment_submission_success.xml`)
Konfirmasi penyelesaian submit rak ke server.

- **Avatar Sukses**:
  - Lingkaran besar 132dp x 132dp dengan background `hero_green_soft`.
  - Teks besar "OK" (42sp Bold `hero_green`).
- **Pesan Konfirmasi**:
  - Headline: "Submit Berhasil" (28sp Bold Navy).
  - Subtitle: "Data scan sudah tersimpan ke server." (16sp Muted).
- **Kartu Ringkasan (`bg_card.xml`)**:
  - Judul: "Ringkasan submit" (16sp Bold Navy).
  - Jumlah baris item terkirim.
  - Waktu submit (jam:menit).
- **Tombol Kembali**:
  - "Kembali ke Rack List" (tinggi 58dp, background `hero_navy`, radius 16dp).

---

### 6.7. Profile Screen (`ProfileFragment.java` & `fragment_profile.xml`)
Informasi petugas, lokasi toko, dan status otentikasi.

- **Avatar Profil**:
  - Lingkaran besar 72dp x 72dp, background `hero_navy`, teks inisial putih 22sp Bold.
  - Nama Lengkap (22sp Bold Navy).
  - Username / Employee ID (14sp Muted).
- **Kartu Detail Akses**:
  - Role petugas (misal: "STORE_STAFF" atau "INVENTORY_CONTROL").
  - Kode dan nama lokasi toko aktif.
  - Status sesi: "Aktif" berwarna `hero_green`.
- **Tombol Logout**:
  - OutlinedButton dengan stroke merah `hero_red` dan teks merah `hero_red`.
  - Disertai teks informasi peringatan bahwa data scan yang tersubmit aman di server.

---

## 7. Pola Interaksi Khusus Ritel (*Retail HHT UX Patterns*)

Berikut adalah aturan interaksi dan penanganan eror yang wajib diadopsi pada aplikasi baru:

### 7.1. Barcode Scanning & Debounce Flow
```
[User Memindai Barcode / Mengetik Manual]
                 |
                 v
        Input < 4 Karakter?
         /              \
       YA                TIDAK
       |                   |
Badge "MENUNGGU"    Debounce 250ms -> Trigger API LookupItem(barcode, scheduleId)
                           |
            +--------------+--------------+
            |                             |
      Sukses (200)                   Gagal (404/422)
            |                             |
Nama Produk Muncul             Tampilkan "Item tidak ditemukan"
Badge "Valid"                  Badge "Not Found"
Fokus Siap Simpan              Field Input Error Message
```

### 7.2. Auto-Focus Management
1. Saat fragment scanner dibuka: `barcodeInput.requestFocus()` otomatis dijalankan (dengan delay 200ms untuk memastikan keyboard/hardware scanner siap).
2. Setelah tombol "Simpan item" ditekan: Form mereset nilai quantity ke 1, membersihkan barcode, dan langsung mengembalikan fokus kursor ke `barcodeInput`.
3. Setelah dismiss dialog error atau dialog delete: Fokus otomatis diarahkan kembali ke `barcodeInput`.
4. Jika rack berstatus **Printed**: Semua input form di-disable (`setEnabled(false)`) dan form input disembunyikan (`visibility = GONE`), beralih ke mode *read-only audit*.

### 7.3. Hardware Scanner Integration
- Pada perangkat HHT industri (Zebra TC Series, Honeywell ScanPal, Urovo), scanner mengirimkan karakter barcode diikuti karakter newline (`\n`) atau Enter keycode (`KeyEvent.KEYCODE_ENTER`).
- Form harus menangani event `EditorInfo.IME_ACTION_DONE` atau Enter key untuk langsung memicu proses validasi dan simpan item tanpa mengharuskan operator menyentuh layar.

### 7.4. Dialog Konfirmasi Berlapis (*Poka-Yoke*)
- **Submit Konfirmasi**: Menampilkan ringkasan total line dan total kuantiti fisik. Operator tidak bisa submit jika draft kosong (0 item).
- **Edit Kuantiti**: Modal dialog dengan input angka otomatis terblok (*selectAllOnFocus*) sehingga operator bisa langsung mengetik angka pengganti tanpa harus menekan tombol backspace berulang kali.
- **Hapus Item**: Konfirmasi dialog mencantumkan nama produk dan barcode yang akan dihapus untuk mencegah salah sentuh.

---

## 8. Arsitektur Data Lokal (*Offline-First Storage*)

Aplikasi mobile Android menggunakan **Room Database (SQLite)** untuk menjamin kelancaran operasional saat koneksi Wi-Fi toko tidak stabil (*blind spot* lorong toko):

### Struktur Entitas Room (`LocalScanDraft`):
```java
@Entity(tableName = "scan_drafts")
public class LocalScanDraft {
    @PrimaryKey(autoGenerate = true)
    public long id;
    
    public String clientScanId;   // UUID unik per scan untuk idempoten submit
    public String scheduleId;     // ID Schedule aktif
    public String rackId;         // ID Rack aktif
    public String barcode;        // Barcode produk
    public String plu;            // Nomor PLU dari MasterData
    public String pluDescription; // Nama deskripsi barang
    public int scanQty;           // Kuantiti hasil hitung fisik
    public String inputType;      // "SCAN" atau "MANUAL"
    public String syncStatus;     // "DRAFT", "SYNCED", "ERROR"
    public long createdAt;        // Timestamp scan lokal
}
```

### Aturan Sinkronisasi:
1. Setiap pemindaian baru selalu disimpan ke Room dengan status `DRAFT`.
2. Saat tombol **Submit** ditekan, aplikasi mengirim seluruh daftar draft berstatus `DRAFT` atau `ERROR` ke endpoint backend `/api/stock-take/scans`.
3. Setelah backend merespons sukses (201/200), status lokal diperbarui menjadi `SYNCED`.
4. Item berstatus `SYNCED` dikunci: tombol edit kuantiti dan tombol hapus disembunyikan untuk menjaga integritas data audit.

---

## 9. Checklist Pembuatan Aplikasi Baru (*Developer & Designer Checklist*)

Saat memulai proyek aplikasi Android baru berdasarkan acuan ini, pastikan checklist berikut terpenuhi:

- [ ] **Warna**: Gunakan file `colors.xml` yang sama. Jangan mengganti `#021541` (Hero Navy) dan `#E41F25` (Hero Red) dengan warna lain.
- [ ] **Theme**: Terapkan tema `Theme.Material3.Light.NoActionBar` dengan `colorPrimary` = `hero_navy` dan `colorSurface` = `hero_surface`.
- [ ] **Status Bar**: Status bar menggunakan warna `hero_navy` dengan ikon putih (`android:windowLightStatusBar = false` pada toolbar navy).
- [ ] **Touch Targets**: Pastikan tombol utama memiliki tinggi minimal 54dp – 56dp agar nyaman ditekan dengan jempol atau saat memakai sarung tangan kerja.
- [ ] **Contrast Check**: Hindari teks abu-abu di atas latar navy. Gunakan putih atau `#DDE5FF`.
- [ ] **Data Entry**: Wajib menyediakan input kuantiti langsung di samping tombol stepper plus/minus.
- [ ] **Offline Resilience**: Selalu sediakan database lokal Room sebagai penampung draft sebelum submit ke server.
- [ ] **Visual Feedback**: Sediakan `SwipeRefreshLayout` di setiap halaman daftar (Dashboard, Schedule, Rack, Scanner) untuk memudahkan refresh manual saat terjadi kendala jaringan.
