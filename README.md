# TernakKU — Aplikasi Mobile Manajemen Peternakan

Aplikasi Android berbasis **Kotlin + Jetpack Compose (Material 3)** dengan arsitektur **MVVM**, **Navigation Compose**, dan autentikasi **JWT** untuk mengelola katalog hewan ternak terintegrasi dengan RESTful API Node.js/Express + MySQL (branch `backend`).

## Teknologi & Library
- **Kotlin + Jetpack Compose (Material 3)** (tanpa XML layout)
- **Navigation Compose** (`androidx.navigation:navigation-compose`)
- **ViewModel Compose + StateFlow** (`androidx.lifecycle:lifecycle-viewmodel-compose`)
- **Retrofit + Converter Gson + OkHttp Logging Interceptor**
- **SharedPreferences** untuk penyimpanan sesi & token JWT (`TokenManager`)

## Struktur Arsitektur MVVM
```text
com.example.ternakku
├── data
│   ├── local/TokenManager.kt          # Penyimpanan JWT & data user di SharedPreferences
│   ├── model/                         # Request/Response DTO & API Error models
│   ├── remote/
│   │   ├── ApiService.kt              # Definisi endpoint REST API
│   │   ├── AuthInterceptor.kt         # Menyisipkan header Authorization: Bearer <token>
│   │   ├── RetrofitClient.kt          # Konfigurasi Retrofit & OkHttp
│   │   └── ApiErrorParser.kt          # Parser error HTTP & jaringan ramah pengguna
│   └── repository/
│       ├── AuthRepository.kt          # Register, Login, Logout, Status Sesi
│       └── HewanRepository.kt         # CRUD Katalog + guard 401/403 auto-logout
├── ui
│   ├── components/CommonComponents.kt # Loading, Error, Empty state, ConfirmDeleteDialog, formatRupiah
│   ├── navigation/
│   │   ├── Screen.kt                  # Sealed class route
│   │   └── TernakNavGraph.kt          # Navigasi, auto-login, dan redirect 401/403
│   ├── screen/                        # LoginScreen, RegisterScreen, HewanListScreen, HewanDetailScreen, HewanFormScreen
│   ├── state/UiState.kt               # Sealed interface Idle/Loading/Success/Error
│   ├── theme/                         # Tema Material 3 TernakKU
│   └── viewmodel/                     # AuthViewModel & HewanViewModel
└── MainActivity.kt
```

## Alur Autentikasi JWT
1. **Register (`POST /api/v1/auth/register`)** → validasi input → arahkan ke Login jika berhasil.
2. **Login (`POST /api/v1/auth/login`)** → token JWT & profil user disimpan ke `SharedPreferences` lewat `TokenManager`.
3. **Auto-Login** → saat aplikasi dibuka, `TernakNavGraph` mengecek `TokenManager.isLoggedIn()`.
4. **AuthInterceptor** → otomatis menambahkan header `Authorization: Bearer <token>` pada setiap request endpoint `/api/v1/hewan/*`.
5. **Middleware 2 Layer di Backend** → `authenticate` (verifikasi token JWT: `401` jika kosong, `403` jika invalid/kedaluwarsa) + `authorize` (verifikasi akun masih aktif di tabel `Accounts`: `403` jika tidak sah).
6. **Auto-Logout pada `401`/`403`** → `HewanRepository` menghapus sesi di `TokenManager` dan memicu `TernakNavGraph` mengarahkan pengguna kembali ke `Login`.

## Cara Menjalankan dari Nol
1. **Jalankan Backend (branch `backend`)**:
   - Pastikan MySQL lokal berjalan dan database `ternak` sudah dibuat (`CREATE DATABASE IF NOT EXISTS ternak;`).
   - Salin `.env.example` menjadi `.env` lalu sesuaikan konfigurasi DB & `JWT_SECRET`.
   - Jalankan `npm install && npm start` (server berjalan di `http://localhost:3000`).
2. **Jalankan Aplikasi Android (branch `main`)**:
   - Buka folder `TernakKU` di Android Studio.
   - **Emulator Android:** otomatis memakai `http://10.0.2.2:3000/api/v1/`.
   - **HP Fisik (USB Debugging):** otomatis memakai `http://127.0.0.1:3000/api/v1/` — jalankan port forwarding sekali setelah colok USB:
     ```bash
     adb reverse tcp:3000 tcp:3000
     ```
   - Sync Gradle dan Run module `app`, atau build dari terminal:
     ```bash
     ./gradlew testDebugUnitTest assembleDebug
     ```
