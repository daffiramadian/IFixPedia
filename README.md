# iFixPedia

iFixPedia adalah aplikasi Android yang mempertemukan klien yang membutuhkan servis laptop atau HP dengan teknisi servis. Aplikasi membantu alur servis dari penyampaian keluhan dan estimasi biaya awal, pencarian teknisi, hingga negosiasi dan pemantauan pengerjaan.

> Proyek akhir Praktikum Pengembangan Aplikasi Perangkat Bergerak (PAPB), Kelompok 3, TIF-B.

## Fitur

### Klien

- Membuat estimasi awal biaya servis dari kategori perangkat, detail kerusakan, urgensi, dan foto pendukung.
- Mencari teknisi aktif melalui peta, memakai lokasi perangkat atau memilih titik secara manual, lalu menyaring berdasarkan kategori dan radius. Kartu hasil juga menampilkan rating dan jumlah ulasan bila tersedia.
- Melihat profil, spesialisasi, rating, dan ulasan teknisi.
- Mengajukan servis, berdiskusi dan bernegosiasi dengan teknisi melalui chat, melihat status servis, serta memberikan ulasan.

### Teknisi

- Mendaftar sebagai mitra dan mengirim dokumen untuk proses verifikasi.
- Menentukan lokasi bengkel dan jenis perangkat yang dilayani.
- Mengelola permintaan servis, mengirim penawaran harga, menyepakati jadwal, dan memperbarui status pengerjaan.
- Mengajukan perubahan profil untuk ditinjau admin.

### Admin

- Memverifikasi pendaftaran teknisi dan meninjau perubahan profil.
- Memantau layanan serta menangani laporan dan moderasi.

Estimasi biaya dari AI adalah gambaran awal untuk membantu diskusi, bukan harga final. Kesepakatan harga dan pembayaran dilakukan langsung antara klien dan teknisi di luar aplikasi.

## Teknologi

- **Kotlin** untuk pengembangan aplikasi Android native.
- **Jetpack Compose dan Material 3** untuk antarmuka, serta Navigation Compose untuk navigasi.
- **ViewModel, Coroutines, Flow/StateFlow, dan Hilt** untuk pengelolaan state, pekerjaan asinkron, dan dependency injection.
- **Supabase** untuk PostgreSQL, autentikasi, penyimpanan berkas, dan sinkronisasi Realtime.
- **Room** untuk menyimpan cache estimasi secara lokal serta preferensi aplikasi: mode terang/gelap, pengaturan notifikasi, status onboarding, dan path avatar lokal. Cache estimasi membantu menampilkan riwayat lokal ketika data server tidak dapat diambil. Room dipakai untuk penyimpanan lokal aplikasi, bukan sebagai database data teknisi pada peta.
- **MapLibre Native Android** untuk menampilkan peta; style Liberty dari **OpenFreeMap** menggunakan data peta OpenStreetMap/OpenMapTiles. **OSRM** menyediakan pratinjau rute berkendara.
- **Groq dan Google Gemini** untuk estimasi biaya berbasis AI; permintaan HTTP dikirim menggunakan Ktor Client.
- **Android Credential Manager** untuk alur masuk dengan Google.

## Arsitektur dan struktur proyek

Struktur utama kode Android diorganisasikan berdasarkan fitur. Lapisan `presentation`, `domain`, dan `data` berada pada paket fitur sesuai kebutuhannya. Infrastruktur bersama diletakkan pada `core`, `data`, `di`, dan `navigation`; beberapa fitur juga memiliki repository atau konfigurasi dependency injection sendiri.

```text
app/src/main/java/com/ifixpedia/app/
├── core/notification/       # Notifikasi dan sinkronisasi realtime
├── data/
│   ├── local/               # Room database, DAO, dan entity
│   ├── remote/supabase/     # Sumber data Supabase bersama
│   └── repository/          # Implementasi repository bersama
├── di/                      # Konfigurasi dependency injection
├── feature/
│   ├── admin/
│   ├── auth/
│   ├── chat/
│   ├── client/
│   │   ├── estimate/
│   │   └── technician_profile/
│   ├── map/
│   ├── onboarding/
│   ├── service_order/
│   └── technician/
├── navigation/              # Rute dan alur navigasi aplikasi
└── ui/theme/                # Tema aplikasi
```

## Persiapan

- Android Studio yang mendukung Android Gradle Plugin 9.3.3.
- JDK 17.
- Android SDK Platform 37.
- Emulator atau perangkat Android 8.0 (API 26) atau lebih baru.
- Koneksi internet dan akses ke proyek Supabase yang dipakai tim.
- Minimal satu API key Groq atau Gemini untuk menggunakan estimasi AI; konfigurasi keduanya memungkinkan mekanisme fallback.

## Menjalankan aplikasi

1. Clone repository dan buka folder root proyek—folder yang berisi `settings.gradle.kts`—di Android Studio.

   ```powershell
   git clone https://github.com/daffiramadian/iFixPedia.git
   cd iFixPedia
   ```

2. Tunggu **Gradle Sync** selesai. Android Studio biasanya membuat `local.properties` dan mengisi `sdk.dir` sesuai lokasi Android SDK di komputer. Jangan hapus baris `sdk.dir` tersebut.

3. Tambahkan konfigurasi berikut ke `local.properties` di root proyek, lalu ganti nilai contoh dengan konfigurasi milik tim:

   ```properties
   SUPABASE_URL=https://<project-ref>.supabase.co
   SUPABASE_ANON_KEY=<supabase-anon-public-key>
   GEMINI_API_KEY=<gemini-api-key>
   GROQ_API_KEY=<groq-api-key>
   # Opsional: ganti jika memakai OAuth client ID lain
   GOOGLE_WEB_CLIENT_ID=<google-web-client-id>
   ```

   `GOOGLE_WEB_CLIENT_ID` memiliki nilai bawaan di konfigurasi proyek. `local.properties` diabaikan oleh Git; jangan unggah file atau nilai kredensial ke repository. Jangan gunakan Supabase `service_role` key di aplikasi Android.

4. Pastikan proyek Supabase tim sudah memiliki schema, kebijakan akses, bucket Storage, dan Realtime yang diperlukan aplikasi. Skrip migrasi/schema Supabase tidak disertakan di repository ini, jadi minta konfigurasi backend kepada maintainer proyek.

5. Pilih konfigurasi **app**, pilih emulator/perangkat, lalu tekan **Run**. Alternatifnya, dari PowerShell pada root proyek jalankan:

   ```powershell
   .\gradlew.bat assembleDebug
   ```

### Catatan kredensial AI

Pada implementasi saat ini, aplikasi membaca `GEMINI_API_KEY` dan `GROQ_API_KEY` ke `BuildConfig` dan mengirim permintaan AI dari perangkat. Nilai yang ditanam dalam APK dapat diekstrak; untuk distribusi produksi, panggilan AI sebaiknya dipindahkan ke backend.

## Layanan eksternal

- Peta dan pratinjau rute memerlukan koneksi internet. Fitur peta menggunakan MapLibre/OpenFreeMap dan OSRM, bukan Google Maps API.
- Pencarian teknisi menggunakan data teknisi di Supabase. Lokasi perangkat hanya dipakai setelah pengguna memberikan izin; pemilihan titik manual tetap tersedia.
- Estimasi AI memerlukan konfigurasi API Groq dan/atau Gemini yang valid.

## Demo

[Video demo aplikasi (Google Drive)](https://drive.google.com/drive/folders/1CvCNql-kXXW47ISLzPcuZMD5uQl16Wr1?usp=sharing)

## Tim Pengembang

Kelompok 3 — Praktikum Pengembangan Aplikasi Perangkat Bergerak, TIF-B, Fakultas Ilmu Komputer, Universitas Brawijaya (2026).

- **Daffi Ramadian** — estimasi biaya servis berbasis LLM.
- **Hassan Nashrallah** — informasi dan reputasi teknisi.
- **Muhammad Roofiif Ghozi** — pencarian teknisi berbasis lokasi.
- **Claresta Rahma El Riyanto** — negosiasi dan kesepakatan harga.

## Atribusi

Peta menggunakan MapLibre Native Android, style Liberty dari OpenFreeMap, dan data geografis OpenStreetMap/OpenMapTiles. Pratinjau rute menggunakan layanan OSRM.
