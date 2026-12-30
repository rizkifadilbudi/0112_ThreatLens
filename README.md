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
