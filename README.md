# 0263_bimbeltrack

> **BimbelTrack: Sistem Informasi Penjadwalan & Manajemen Sesi Bimbingan Belajar Siswa**  
> Proyek Tugas Akhir Mata Kuliah Pengembangan Aplikasi Mobile (PAM) 2026  
> **NIM:** 20240140263  
> **Akun GitHub:** [@Andhikaryanstito](https://github.com/Andhikaryanstito)  
> **API Repository:** [0263_API_bimbeltrack](https://github.com/Andhikaryanstito/0263_API_bimbeltrack)  

---

## 1. Deskripsi Proyek
**BimbelTrack** adalah aplikasi bimbingan belajar akademik berbasis Android native (**Kotlin, Jetpack Compose, MVVM**) yang terintegrasi dengan layanan REST API backend **PostgreSQL**. Aplikasi ini mendigitalkan pencatatan sesi bimbingan dan presensi belajar siswa, serta memfasilitasi interaksi akademik antara dua peran pengguna:

1. **Role Siswa:** Melihat dan mencari program bimbingan belajar, melihat profil serta jadwal ketersediaan tentor, memesan jadwal sesi bimbingan, mengubah atau membatalkan jadwal, melihat riwayat presensi serta evaluasi nilai latihan, dan mengunduh lembar perkembangan belajar (PDF).
2. **Role Tentor:** Mengelola daftar program bimbingan, mengatur jadwal ketersediaan mengajar, menyetujui atau membatalkan sesi masuk, mencatat kehadiran siswa (Hadir, Izin, Alpa), mengisi nilai latihan serta catatan evaluasi, dan mengunduh laporan rekapitulasi sesi mengajar (PDF).

---

## 2. Arsitektur & Pemenuhan Rubrik PAM 2026

| No | Kategori Rubrik | Implementasi pada BimbelTrack | Status |
|:--:|:---|:---|:---:|
| 1 | **Authentication** | Login, Register, Logout & Refresh Token JWT (Android Keystore) | :white_check_mark: Terintegrasi |
| 2 | **Authorization** | 2 Level Peran: **Siswa** & **Tentor** (Role-Based UI) | :white_check_mark: Rute & Beranda Terpisah |
| 3 | **Navigasi & Routing** | Multi-page app murni menggunakan **Navigation Compose** (`Screen.kt` & `BimbelTrackNavHost.kt`) | :white_check_mark: NavHost Aktif |
| 4 | **State Management** | Arsitektur **MVVM + Domain Ringkas & AppContainer** | :white_check_mark: StateFlow & DI Manual Aktif |
| 5 | **Tabel / Entitas Data** | 4 Entitas Relasional PostgreSQL: `ProgramBimbel`, `ProfilTentor`, `JadwalSesi`, `CatatanEvaluasi` + `User` | :white_check_mark: Selaras dengan SRS |
| 6 | **5 Fitur CRUDS** | Create, Read, Update, Delete, dan Search terintegrasi pada kedua peran | :white_check_mark: Program, Jadwal & Evaluasi Aktif |
| 7 | **REST API & Database** | HTTP Client ke backend `0263_API_bimbeltrack` dengan **PostgreSQL** (tanpa Room DB) + **Kotlinx Serialization (`@Serializable`)** | :white_check_mark: Terhubung Retrofit & `@Serializable` |
| 8 | **File Storage** | Simpan dan baca berkas laporan PDF perkembangan belajar & rekap sesi di perangkat | :white_check_mark: PDF Lokal & FileProvider Aktif |
| 9 | **UI/UX** | Antarmuka murni menggunakan **Jetpack Compose** Material 3 (identitas terpadu) | :white_check_mark: Gradasi `Biru → Teal`, Bento & Bottom Nav Klasik |

---

## 3. Struktur Direktori Proyek (MVVM + Domain Ringkas)

```text
com.example.a0263_bimbeltrack/
├── data/
│   ├── local/         # Penyimpanan aman lokal (TokenManager & PdfReportGenerator)
│   ├── model/         # Model User, DTO & 4 Entitas Utama (ProgramBimbel, ProfilTentor, JadwalSesi, CatatanEvaluasi)
│   ├── remote/        # Daftar endpoint REST API (ApiEndpoints.kt), ApiService & RetrofitClient
│   └── repository/    # Implementasi repository penghubung data REST API & lokal dengan ViewModel
├── di/
│   └── AppContainer.kt # Wadah dependency injection manual (token, API, repository)
├── domain/
│   ├── repository/    # 6 kontrak interface repository (*RepositoryContract.kt)
│   └── validator/     # Aturan validasi bisnis murni (JadwalValidator, EvaluasiValidator)
├── ui/
│   ├── components/    # Komponen reusable Material 3 (badge, banner, picker tanggal/jam, loading)
│   ├── navigation/    # Rute dan graph Navigation Compose (Screen.kt & BimbelTrackNavHost.kt)
│   ├── screens/       # Halaman antarmuka per kelompok (auth/, home/, siswa/, tentor/)
│   ├── theme/         # Material Theme Royal Indigo (Color, Type, Theme)
│   └── viewmodel/     # ViewModel berbasis StateFlow untuk seluruh fitur Siswa dan Tentor
└── MainActivity.kt    # Entry point aplikasi
```

> **Catatan:** Unit test lokal tersedia di `app/src/test/` dan panduan peta alur kode untuk persiapan UCP tersedia di [`docs/PETA_KODE.md`](docs/PETA_KODE.md).

---

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **BimbelTrack** berdasarkan riwayat git commit secara bertahap:

### :date: Minggu 1 / Pertemuan 9 (16 November 2026 - 22 November 2026)
* **Inisiasi & Setup Proyek** ( `5ae2c49` , `e245f37` ): Initial commit proyek Android Jetpack Compose, konfigurasi `.gitignore`, Gradle Kotlin DSL, serta penataan kerangka struktur folder arsitektur MVVM.
* **Model Entitas & Rute Navigasi Awal** ( `a3d21ac` , `ec9d057` , `3dd44f8` ): Pembuatan 4 data class entitas utama, penyiapan rute dasar `Screen.kt` berbasis Navigation Compose untuk peran Siswa serta Tentor, dan dokumentasi awal `README.md`.

### :date: Minggu 2 / Pertemuan 10 (23 November 2026 - 26 November 2026)
* **Sinkronisasi Dokumentasi & Persiapan Backend** ( `97594ea` ): Penyelarasan spesifikasi basis data **PostgreSQL**, penautan repositori backend `0263_API_bimbeltrack`, serta pembaruan format catatan progress mingguan selama tahap finalisasi dokumen SRS.

### :date: Minggu 3 / Pertemuan 11 (27 November 2026 - 6 Desember 2026)
* **Penyelarasan Model Data & Konfigurasi Endpoint API** ( `bd9f255` , `1e7fa16` ): Pembaruan `ProfilTentor.kt` (menghapus field rating dan menambahkan `userId` serta `jadwalKetersediaan` agar selaras dengan SRS & ERD), penambahan model `User.kt` (`AuthResponse` JWT), serta pembuatan daftar konstanta endpoint di `ApiEndpoints.kt`.
* **Sinkronisasi Penuh Model, Endpoint, dan Rute Navigasi dengan SRS v1.0** ( `6447c2c` , `46a9929` , `ccbf83b` ): Penyesuaian model `ProgramBimbel.kt` (`tentorId`), `JadwalSesi.kt` (5 status sesi & metode `Tatap Muka`/`Online`), dan `CatatanEvaluasi.kt` (`nilaiLatihan` nullable untuk `Izin`/`Alpa`), pelengkapan endpoint logout/konfirmasi/laporan PDF di `ApiEndpoints.kt`, serta pemetaan seluruh rute layar Siswa dan Tentor di `Screen.kt`.

### :date: Minggu 4 / Pertemuan 12 (7 Desember 2026 - 13 Desember 2026)
* **Konfigurasi Dependensi & Lapisan Jaringan JWT** ( `2bea0f2` , `15e2fec` ): Penambahan dependensi Navigation Compose, ViewModel Compose, Retrofit, OkHttp, dan AndroidX Security Crypto (`minSdk = 26` sesuai SRS), implementasi `TokenManager.kt` terenkripsi (Android Keystore), `ApiService.kt`, serta `RetrofitClient.kt` dengan `AuthInterceptor` dan pembaruan otomatis Refresh Token.
* **Implementasi Autentikasi MVVM & Navigasi Peran** ( `4fe34eb` , `bccb437` , `4a3bc48` ): Pembuatan `AuthRepository.kt` dan `AuthViewModel.kt` (validasi form lokal & StateFlow), layar Jetpack Compose Material 3 `LoginScreen.kt`, `RegisterScreen.kt`, dan `RoleHomeScreen.kt` (Beranda Siswa & Tentor), serta integrasi `BimbelTrackNavHost.kt` pada `MainActivity.kt`.

### :date: Minggu 5 / Pertemuan 13 (14 Desember 2026 - 20 Desember 2026)
* **Sinkronisasi DTO Gson & Modul Profil Tentor** ( `b4bcee8` , `e1e9340` ): Pelengkapan anotasi `@SerializedName` pada model data serta endpoint Profil Tentor, Program, dan Jadwal pada `ApiService.kt`, dilanjutkan pembuatan `ProfilTentorRepository`, `ProfilTentorViewModel`, dan layar `ProfilTentorScreen.kt`.
* **Implementasi CRUDS Program Bimbel & Integrasi Navigasi** ( `487b750` , `4020e72` , `f1cdda5` ): Pembuatan `ProgramRepository`, `ProgramViewModel`, layar Siswa (`KatalogProgramScreen` dengan pencarian & `DetailProgramScreen`), layar Tentor (`KelolaProgramScreen` dengan dialog konfirmasi hapus & `FormProgramScreen`), serta penghubungan menu beranda ke `BimbelTrackNavHost.kt`.
* **Komponen Reusable Material 3 & Modul Jadwal Sesi Siswa** ( `0c1cef8` , `1fb744f` , `2343a49` , `82d51df` , `bebbba8` , `6534aae` , `81f6662` , `392eb30` , `468d550` , `6abd805` , `8bb6ac3` ): Penambahan `LoadingView`, `EmptyStateView`, `MessageBanner`, `StatusSesiBadge` (5 status + kedaluwarsa), `JadwalValidator`, `JadwalRepository`, `JadwalViewModel`, layar `PesanJadwalScreen`, `DaftarJadwalSiswaScreen` (dengan dialog konfirmasi batal), dan `RescheduleJadwalScreen`, serta integrasi alur jadwal Siswa ke `BimbelTrackNavHost.kt`.

### :date: Minggu 6 / Pertemuan 14 (21 Desember 2026 - 27 Desember 2026)
* **Modul Jadwal Masuk Tentor** ( `57297df` , `d7a00c8` ): Pembuatan `DaftarJadwalTentorScreen.kt` (pencarian nama Siswa, dialog Setujui/Tolak untuk status `Menunggu` aktif, dan dialog Batalkan untuk status `Terjadwal`) serta penghubungan menu Tentor ke `BimbelTrackNavHost.kt`.
* **Lapisan Data & Logika Modul Presensi Evaluasi** ( `4917476` , `3d8e82d` , `b47e435` , `aa6b3e9` , `1037347` ): Penambahan `EvaluasiValidator.kt`, DTO & endpoint `ApiService.kt`, `StatusKehadiranBadge.kt`, `EvaluasiRepository.kt`, dan `EvaluasiViewModel.kt`.
* **Antarmuka Presensi, Riwayat Evaluasi & Integrasi NavHost** ( `9304cb3` , `5004dbc` , `b3bd0a0` , `07bacf1` , `b34c691` , `a91f8a7` , `cf44d07` ): Pembuatan `FormEvaluasiScreen.kt` (pencatatan & pembaruan evaluasi dengan logika nilai `Hadir`/`Izin`/`Alpa`), `RiwayatEvaluasiSiswaScreen.kt` (baca-saja + pencarian), `RiwayatEvaluasiTentorScreen.kt` (daftar & tombol perbarui evaluasi), tombol Catat Evaluasi pada `DaftarJadwalTentorScreen.kt`, serta integrasi ke `RoleHomeScreen.kt` dan `BimbelTrackNavHost.kt`.
* **Modul Laporan PDF (`Local File Storage`) & Kompatibilitas SDK** ( `7779bb5` , `8468bc1` , `5d30d9a` , `45e7af7` , `a5afbc5` , `831acfa` , `e8f9cac` , `2168f8a` , `a343331` , `269261c` ): Pembaruan `compileSdk` 37.1, penambahan DTO & endpoint laporan PDF, `FileProvider`, `PdfReportGenerator.kt` (Scoped Storage + `PdfDocument`), `LaporanRepository`, `LaporanViewModel`, layar `LaporanPdfSiswaScreen`, `LaporanPdfTentorScreen`, serta integrasi penuh ke `BimbelTrackNavHost.kt`.
* **Pembaruan UI/UX Material 3 Royal Indigo & Pemilih Jadwal Interaktif** ( `84dec31` , `155a6b7` , `8a58af2` , `e6fcaec` , `8a507b4` , `fdc5dce` , `15dc365` , `80b7a7b` , `ccd7fb5` , `337678a` , `49db38d` , `130f81a` , `c3b1c75` , `9606a73` , `c0c382b` , `3253f75` , `cbf4676` , `cb46a41` , `fdb7998` , `16aa6f6` , `acf3f4f` ): Penambahan ikon Material 3 (`material-icons-extended`), palet Royal Indigo & Sky lembut, format Rupiah, pembaruan Login & Register, Hero Gradient + Grid 2x2 + Bottom Navigation Bar pada Beranda, `DatePicker` & `TimePicker` interaktif pada pemesanan/reschedule jadwal, serta penyelarasan kartu modern pada seluruh layar Siswa dan Tentor.
* **Perapian Arsitektur Ringkas (`domain/`, `di/`), Unit Test & Peta Kode** ( `5a5bf4a` , `8be4315` , `2c12923` , `7344c1b` , `ec2ffbe` , `2b9690a` , `189f51e` , `ddcf2be` , `bec5fa3` , `0afd3ab` , `e98f123` , `2f69903` , `4d75a4a` , `ed19f27` , `4b65ce9` ): Perbaikan peringatan `Locale` pada `FormatUtils`, pemindahan validator ke `domain/validator`, penambahan 6 kontrak repository di `domain/repository`, wadah dependency injection manual `AppContainer.kt`, penyederhanaan `MainActivity.kt`, penambahan unit test (`JadwalValidatorTest`, `EvaluasiValidatorTest`, `FormatUtilsTest`), serta panduan navigasi kode UCP pada `docs/PETA_KODE.md`.

### :date: Minggu 7 / Pertemuan 15 (28 Desember 2026 - 3 Januari 2027)
* **Sinkronisasi Dokumentasi & Finalisasi Menuju UCP** ( `5a58612` ): Pembaruan tabel pemenuhan rubrik, diagram struktur direktori (`di/`, `domain/`, `data/local/`, `ui/viewmodel/`), tautan `docs/PETA_KODE.md`, serta log progress commit pada `README.md`.
* **Audit & Penguatan Validasi Menyeluruh (Fase 1)** ( `8688868` , `17e9761` , `8b71743` , `4b5fe98` , `f48db17` , `bed30a2` ): Validasi ketat registrasi/login (kompleksitas sandi min. 8 karakter, konfirmasi sandi, ingat email terakhir, kode identitas dinamis `SIS-XXXX`/`TNT-XXXX`), profil tentor mode lihat/edit dengan linearitas gelar–mapel dan pemilih hari/jam, validasi program bimbel & filter jenjang, validasi jadwal (+90 hari, 5 status persis SRS + penanda `Kedaluwarsa`, urutan prioritas, batas evaluasi sesi selesai), sanitasi nilai & catatan evaluasi, kode identitas pada PDF, serta perbaikan `FLAG_ACTIVITY_NEW_TASK` pada `Intent.createChooser` pembuka PDF.
* **Migrasi `@Serializable`, Redesign UI/UX & Penyempurnaan Validasi (Fase 2)** ( `8a7beb6` , `de607d2` , `813c253` , `7635b05` , `6e94fb9` , `01dcded` ): Migrasi parsing JSON Retrofit dari Gson ke **Kotlinx Serialization (`@Serializable`)** lengkap dengan `FlexibleDoubleSerializer` (`JsonConfig.kt`) dan `SerializationTest.kt`; penyelarasan antarmuka terpadu kedua peran dengan gradasi **`Biru Deep → Royal Blue → Teal`**, aksen Canvas *Aurora Silk Waves* pada Login/Register dan *Luxury Precision Lines* pada Hero Card Beranda, `SapphireBackdrop`, kartu putih ber-bayangan rapi, serta bottom navigation bar klasik; penambahan validasi durasi 30–180 menit kelipatan 30 menit + chip `Durasi Cepat`, validasi ketersediaan Tentor, panel `Status Slot` aman privasi, batas biaya minimal Rp 20.000/pertemuan, serta 48 unit test lokal lulus.

### :date: Minggu 8 / Pertemuan 16 (1 Januari 2027 - Finalisasi & Persiapan Presentasi Akhir)
* **Audit Menyeluruh SRS v1.0 & Pembersihan State Sesi** ( `175fd35` ): Melakukan pengecekan ulang kesesuaian 23 kebutuhan fungsional (REQ-1 s.d. REQ-23) dan 22 Activity Diagram SRS terhadap aplikasi. Menambahkan pembersihan state seluruh ViewModel secara otomatis saat pengguna keluar (`Logout`) agar perpindahan akun Siswa dan Tentor selalu bersih tanpa sisa berkas PDF sebelumnya, menyelaraskan tampilan tombol Ubah/Batalkan jadwal agar otomatis tersembunyi ketika sesi sudah melewati jam mulai (`has_started`), serta menyambungkan daftar program milik Tentor langsung ke endpoint `GET /api/programs/me` sesuai Activity Diagram B.2.7. Aplikasi telah lulus build Gradle dan seluruh unit test serta siap untuk presentasi dan demonstrasi akhir.