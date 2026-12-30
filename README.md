# ThreatLens — Aplikasi Mobile Android

Aplikasi mobile Android **ThreatLens** (Platform Pelaporan dan Pemantauan Ancaman Keamanan Siber Berbasis Partisipasi Masyarakat) dibangun menggunakan **Kotlin**, **Jetpack Compose (Material 3)**, **Navigation Compose**, dan arsitektur **MVVM** sesuai dokumen **SRS-THREATLENS-v2.0**.

## Arsitektur & Teknologi
- **UI**: Jetpack Compose murni (Material 3, tema Cyber Navy)
- **Arsitektur**: MVVM (`model`, `data/local`, `data/remote`, `data/repository`, `viewmodel`, `ui`)
- **Networking**: Retrofit 2 + OkHttp 4 + JWT Auto-Refresh Authenticator
- **Penyimpanan Lokal**: DataStore Preferences (token sesi) & Local File Storage (bukti gambar & ekspor offline), tanpa Room Database

## Struktur Package `model`
- `ApiResponse.kt` — Wrapper respon standar REST API
- `AuthModels.kt` — Sesi pengguna, request & respon autentikasi (Login, Register, Refresh Token)
- `UserModels.kt` — Entitas pengguna, update profil, dan manajemen user Admin
- `CategoryModels.kt` — Entitas dan request kategori ancaman
- `ReportModels.kt` — Entitas laporan ancaman, detail laporan, edit, dan moderasi Admin
- `ReportNoteModels.kt` — Catatan keterangan & verifikasi Admin
- `WatchlistModels.kt` — Entitas dan request Threat Watchlist
- `DashboardModels.kt` — Statistik dashboard dan model file tersimpan lokal

## Cara Menjalankan Aplikasi
1. Pastikan server backend **0112_API_ThreatLens** aktif (Vercel atau lokal port `3000`).
2. Buka folder proyek ini di **Android Studio** dan lakukan **Sync Project with Gradle Files**.
3. Atur `BASE_URL` pada `app/build.gradle.kts`:
   - Production (Vercel): `https://0112apithreatlens.vercel.app/`
   - Emulator Android (lokal): `http://10.0.2.2:3000/`
   - Perangkat Fisik (Wi-Fi yang sama): `http://<IP-LOKAL-PC>:3000/`
4. Jalankan **Build -> Make Project** (`Ctrl + F9`) lalu **Run** pada perangkat Android (minimal API 24).

## Catatan Progres Mingguan

### Week 1
- Inisialisasi proyek Android Jetpack Compose, Gradle Version Catalog, dan konfigurasi `AndroidManifest.xml` (izin internet & mode portrait).
- Implementasi tema Material 3 **Cyber Navy** (`Color.kt`, `Theme.kt`, `Type.kt`).
- Pembuatan model DTO API, penyimpanan sesi aman dengan **DataStore** (`TokenManager`), dan **LocalFileStorage** untuk bukti gambar serta ekspor offline.
- Konfigurasi **Retrofit + OkHttp** lengkap dengan `AuthInterceptor` (injeksi Bearer Token) dan `TokenAuthenticator` (auto-refresh JWT pada HTTP 401).
- Implementasi `ThreatLensRepository`, `AuthViewModel`, dan `ThreatLensViewModelFactory`.

### Week 2
- Implementasi penuh `ReportViewModel`, `WatchlistViewModel`, dan `MasterViewModel` berbasis `StateFlow`.
- Pembangunan komponen UI reusable (`StatusBadge`, `StatCard`, `SearchBarField`, `EmptyStateView`, `ConfirmActionDialog`).
- Pembangunan seluruh layar Jetpack Compose:
  - **Autentikasi**: `LoginScreen` dan `RegisterScreen` dengan validasi form.
  - **Dashboard**: `UserHomeScreen` dan `AdminDashboardScreen` (antrean laporan pending & KPI statistik).
  - **Laporan Ancaman**: `ReportListScreen` (pencarian & filter status), `CreateReportScreen` (upload gambar bukti lokal), dan `ReportDetailScreen` (moderasi Approve/Reject + promosi Watchlist, Edit, Hapus, CRUD Keterangan Admin, serta ekspor ringkasan lokal).
  - **Threat Watchlist & Offline Storage**: `WatchlistScreen` (CRUDS Admin, pencarian User, ekspor lokal) dan `SavedFilesScreen` (baca/hapus file lokal offline).
  - **Master Data & Profil**: `MasterManageScreen` (CRUDS Kategori, Pengguna, Riwayat Verifikasi) dan `ProfileScreen` (Edit Profil & Logout dengan konfirmasi).
- Integrasi **Navigation Compose** dengan Role-Based Bottom Navigation Bar (`User` vs `Admin`) dan pembersihan backstack saat Login/Logout.
- Pemisahan package `model` menjadi 8 file terpisah per domain agar struktur kode lebih bersih dan mudah dipelihara.
- Integrasi `BASE_URL` mobile dengan backend produksi di Vercel (`https://0112apithreatlens.vercel.app/`).
