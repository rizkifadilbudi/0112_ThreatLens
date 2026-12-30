# ThreatLens — Aplikasi Mobile Android

Aplikasi mobile Android **ThreatLens** (Platform Pelaporan dan Pemantauan Ancaman Keamanan Siber Berbasis Partisipasi Masyarakat) dibangun menggunakan **Kotlin**, **Jetpack Compose (Material 3)**, **Navigation Compose**, dan arsitektur **MVVM** sesuai dokumen **SRS-THREATLENS-v2.0**.

## Arsitektur & Teknologi
- **UI**: Jetpack Compose murni (Material 3, tema Cyber Navy)
- **Arsitektur**: MVVM (`model`, `data/local`, `data/remote`, `data/repository`, `viewmodel`, `ui`)
- **Networking**: Retrofit 2 + OkHttp 4 + JWT Auto-Refresh Authenticator
- **Penyimpanan Lokal**: DataStore Preferences (token sesi) & Local File Storage (bukti gambar & ekspor offline), tanpa Room Database

## Catatan Progres Mingguan
### Week 1
- Inisialisasi proyek Android Jetpack Compose, Version Catalog, dan tema Material 3 Cyber Navy.
- Pembuatan model DTO API, DataStore TokenManager, LocalFileStorage, RetrofitClient (JWT auto-refresh), Repository, dan AuthViewModel.

## Cara Menjalankan Aplikasi
1. Pastikan server backend **0112_API_ThreatLens** sudah berjalan di port `3000`.
2. Buka folder proyek ini di **Android Studio** dan lakukan **Sync Project with Gradle Files**.
3. Atur `BASE_URL` pada `app/build.gradle.kts`:
   - Emulator Android: `http://10.0.2.2:3000/` (default)
   - Perangkat Fisik (Wi-Fi yang sama): `http://<IP-LOKAL-PC>:3000/`
4. Jalankan **Build -> Make Project** (`Ctrl + F9`) lalu **Run** pada perangkat Android (minimal API 24).

### Week 2
- Implementasi ReportViewModel, WatchlistViewModel, dan MasterViewModel.
- Pembangunan seluruh layar Jetpack Compose untuk User & Admin (Auth, Dashboard, Laporan, Moderasi, Watchlist, File Tersimpan, Kelola Master, Profil).
- Integrasi Navigation Compose berbasis peran (Role-Based Bottom Navigation Bar) dan konfirmasi logout aman.
