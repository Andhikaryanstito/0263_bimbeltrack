# Peta Kode BimbelTrack — Panduan Cepat Wawancara UCP

Dokumen 1 halaman ini dibuat supaya kamu bisa **menemukan file dan menjelaskan alur logika setiap fitur dalam hitungan detik** saat ujian UCP/demo.

## 1. Alur Arsitektur (Clean Architecture Ringkas + MVVM)

```text
Screen (Jetpack Compose)
   └──> ViewModel (StateFlow & aksi UI)
           ├──> Validator (domain/validator/)      # Aturan bisnis lokal
           └──> RepositoryContract (domain/)       # Kontrak interface
                   └──> Repository (data/)         # Implementasi REST API / PDF
                           └──> ApiService (Retrofit) / TokenManager / PdfReportGenerator
                                   └──> Backend Node.js Express (0263_API_bimbeltrack)
                                           └──> PostgreSQL (5 tabel)
```

> Semua repository dirakit di **satu titik pusat**: `di/AppContainer.kt` lalu dipakai di `MainActivity.kt`.

## 2. Daftar File per Fitur (Sesuai SRS v1.0)

| Fitur / Kebutuhan SRS | Layar (UI) | ViewModel | Aturan Bisnis / Lokal | Repository & Kontrak | Backend Controller (`0263_API_bimbeltrack`) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Autentikasi JWT** (`REQ-1`–`REQ-5`) | `ui/screens/auth/LoginScreen.kt`, `RegisterScreen.kt` | `AuthViewModel.kt` | `data/local/TokenManager.kt`, `data/remote/RetrofitClient.kt` (Refresh Token) | `AuthRepository.kt` ↔ `AuthRepositoryContract.kt` | `src/controllers/authController.js`, `src/middleware/authMiddleware.js` |
| **Beranda & Navigasi Peran** (`REQ-4`) | `ui/screens/home/RoleHomeScreen.kt` | `AuthViewModel.kt` | `ui/navigation/Screen.kt`, `BimbelTrackNavHost.kt` | — | Role check di `authMiddleware.js` |
| **Profil Tentor** (`REQ-8`) | `ui/screens/tentor/ProfilTentorScreen.kt` | `ProfilTentorViewModel.kt` | — | `ProfilTentorRepository.kt` ↔ `ProfilTentorRepositoryContract.kt` | `src/controllers/profilTentorController.js` |
| **CRUDS Program Bimbel** (`REQ-6`–`REQ-10`) | Siswa: `KatalogProgramScreen.kt`, `DetailProgramScreen.kt`<br>Tentor: `KelolaProgramScreen.kt`, `FormProgramScreen.kt` | `ProgramViewModel.kt` | `ui/components/FormatUtils.kt` (Rupiah) | `ProgramRepository.kt` ↔ `ProgramRepositoryContract.kt` | `src/controllers/programController.js` (`ON DELETE RESTRICT`) |
| **Jadwal Sesi & Anti-Bentrok** (`REQ-11`–`REQ-14`, `REQ-22`) | Siswa: `PesanJadwalScreen.kt`, `DaftarJadwalSiswaScreen.kt`, `RescheduleJadwalScreen.kt`<br>Tentor: `DaftarJadwalTentorScreen.kt` | `JadwalViewModel.kt` | `domain/validator/JadwalValidator.kt`, `ui/components/SchedulePickers.kt`, `StatusSesiBadge.kt` | `JadwalRepository.kt` ↔ `JadwalRepositoryContract.kt` | `src/controllers/jadwalController.js` (`BEGIN` + lock Siswa→Tentor + `COMMIT`/`ROLLBACK`) |
| **Presensi & Evaluasi** (`REQ-15`–`REQ-18`) | Siswa: `RiwayatEvaluasiSiswaScreen.kt`<br>Tentor: `FormEvaluasiScreen.kt`, `RiwayatEvaluasiTentorScreen.kt` | `EvaluasiViewModel.kt` | `domain/validator/EvaluasiValidator.kt`, `ui/components/StatusKehadiranBadge.kt` | `EvaluasiRepository.kt` ↔ `EvaluasiRepositoryContract.kt` | `src/controllers/evaluasiController.js` (`Hadir` 0–100, `Izin`/`Alpa` `NULL`) |
| **Laporan PDF Lokal** (`REQ-19`–`REQ-21`) | Siswa: `LaporanPdfSiswaScreen.kt`<br>Tentor: `LaporanPdfTentorScreen.kt` | `LaporanViewModel.kt` | `data/local/PdfReportGenerator.kt`, `res/xml/file_paths.xml` (`FileProvider`) | `LaporanRepository.kt` ↔ `LaporanRepositoryContract.kt` | `src/controllers/laporanController.js` |

## 3. Pertanyaan Cepat yang Sering Muncul Saat Wawancara UCP

- **Di mana tempat menyimpan token JWT dengan aman?**
  `data/local/TokenManager.kt` (`EncryptedSharedPreferences` + `MasterKey` Android Keystore).
- **Di mana auto-refresh Access Token kalau 401?**
  `data/remote/RetrofitClient.kt` (bagian `tokenAuthenticator`).
- **Di mana validasi jadwal sebelum dikirim ke server?**
  `domain/validator/JadwalValidator.kt` (diuji di `JadwalValidatorTest.kt`).
- **Di mana pencegahan bentrok jadwal & race condition di server?**
  `0263_API_bimbeltrack/src/controllers/jadwalController.js` (transaksi `BEGIN`, `SELECT ... FOR UPDATE` Siswa lalu Tentor, `COMMIT`/`ROLLBACK`).
- **Di mana aturan nilai 0–100 saat Hadir dan `NULL` saat Izin/Alpa?**
  Frontend: `domain/validator/EvaluasiValidator.kt` & `FormEvaluasiScreen.kt`. Backend & DB: `evaluasiController.js` & `schema.sql`.
- **Di mana file PDF dibuat, disimpan, dan dibuka kembali?**
  `data/local/PdfReportGenerator.kt` (`PdfDocument` + Scoped Storage `MediaStore` + `FileProvider`).
- **Bagaimana UI tidak langsung menyentuh Retrofit?**
  Semua ViewModel hanya memanggil *interface* di `domain/repository/*Contract.kt`, dan implementasinya disuntikkan dari `di/AppContainer.kt`.
