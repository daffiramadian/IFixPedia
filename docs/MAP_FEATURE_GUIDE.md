# Fitur Peta Klien iFixPedia

Panduan singkat untuk menjalankan peta, memahami sumber datanya, dan menyambungkannya dengan alur aplikasi lain.

## Teknologi

- **MapLibre Native Android** menampilkan peta, marker, dan garis rute.
- **OpenFreeMap Liberty** menyediakan tampilan peta. Peta memerlukan internet, tanpa API key Google Maps.
- **Supabase** menjadi sumber data teknisi dan koordinat bengkel.
- **OSRM** menghitung pratinjau rute jalan. Tidak ada navigasi belokan atau pelacakan perjalanan.

## Fitur yang tersedia

- Menampilkan teknisi aktif sebagai marker dan kartu.
- Memfilter teknisi berdasarkan kategori Laptop/HP dan radius 1, 2, 5, 10, atau 20 km.
- Memakai lokasi GPS perangkat atau memilih titik pencarian manual dengan menggeser peta. Pemilihan manual tidak memerlukan izin lokasi.
- Membuka profil teknisi dari kartu.
- Menampilkan pratinjau rute jalan ke teknisi yang dipilih.
- Memilih dan menyimpan koordinat bengkel lewat layar pemilih lokasi untuk akun teknisi/admin yang berhak.

> **Catatan alur:** tombol pilih teknisi saat ini hanya membuat pratinjau pilihan; belum membuat booking atau baris baru di `service_requests`.

## Sumber data Supabase

Map membaca tabel `technicians` dan relasi nama profil. Data ditampilkan jika:

- `verification_status` bernilai `active`;
- `latitude` dan `longitude` terisi serta berada dalam rentang koordinat yang valid.

Kolom yang dipakai mencakup `id`, `shop_name`, `bio`, `specialization`, `latitude`, `longitude`, `photo_path`, `verification_status`, serta nama dari `profiles.full_name`. `technicians.id` harus merujuk ke profil teknisi yang sesuai; jangan memakai UUID acak.

Peta hanya membaca data yang ada. Alur pendaftaran teknisi di aplikasi belum membuat baris `technicians`; saat fitur pendaftaran disambungkan, alur tersebut perlu membuat atau memperbarui baris dengan ID profil yang sama, koordinat bengkel, dan status verifikasi.

## Menjalankan di Android Studio

1. Buka folder root proyek `iFixPedia` dan tunggu **Gradle Sync** selesai.
2. Pastikan `local.properties` di komputer memiliki `SUPABASE_URL` dan `SUPABASE_ANON_KEY` untuk proyek yang digunakan. File ini diabaikan Git; jangan menaruh kredensial di source code atau mengunggah file tersebut.
3. Pilih konfigurasi `app` dan emulator/perangkat Android, lalu tekan **Run**.
4. Untuk alur normal, masuk sebagai klien, lanjutkan estimasi, lalu pilih **Cari Teknisi**.

Untuk membuka peta langsung saat pengembangan, tambahkan `MAP_TEST_MODE=true` di `local.properties`, lakukan Gradle Sync, lalu jalankan **debug**. Hapus baris atau ubah ke `false` untuk kembali ke alur normal. Flag ini tidak mengubah alur build release.

## Cara mencoba peta

1. Pastikan perangkat/emulator memiliki koneksi internet dan ada teknisi berstatus `active` dengan koordinat valid.
2. Coba filter kategori dan radius.
3. Ketuk **Lokasi pencarian**, geser peta sampai pin tengah menunjuk lokasi yang diinginkan, lalu tekan **Gunakan titik ini**. Pencarian teknisi memakai titik tersebut.
4. Ketuk marker atau kartu untuk melihat teknisi dan membuka profil. Kembali ke peta untuk memastikan titik pencarian tetap tersimpan.
5. Gunakan tombol lokasi untuk meminta GPS, atau pilih **Lihat jalur** untuk pratinjau rute jalan.

Jika GPS ditolak atau tidak tersedia, peta tetap dapat dipakai dengan pemilihan manual. Jika tidak ada teknisi yang memenuhi kategori dan radius, perluas radius atau periksa data pada tabel `technicians`.

## Titik integrasi kode

- Layar peta: `feature/map/presentation/ClientTechnicianMapScreen.kt`.
- Pembacaan dan pembaruan lokasi teknisi: `feature/map/data/MapTechnicianRepository.kt`.
- Profil teknisi: `feature/client/technician_profile/`.
- Rute aplikasi dari hasil estimasi ke peta dan dari kartu ke profil: `navigation/AppNavGraph.kt`.
- Titik masuk peta: `client/technician-map/{category}`.

Saat menyambungkan alur fitur lain, gunakan rute tersebut dan teruskan kategori perangkat yang dipilih. Perubahan lokasi bengkel memerlukan sesi akun dan pemeriksaan role; kebijakan akses Supabase/RLS juga harus mengizinkan operasi yang diperlukan.
