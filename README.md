# CHIEL NEX MUSIC PLAYER

Aplikasi Android pemutar audio lokal dengan tampilan terinspirasi dari kartu pemutar musik pada video referensi: panel gelap membulat, cover persegi, judul/artis, progress, kontrol transport, volume, dan tombol pilih lagu.

## Fitur yang sudah ada
- Memilih beberapa file audio dari penyimpanan melalui Android document picker.
- Memutar, pause, next, previous.
- Progress dan durasi.
- Kontrol volume aplikasi.
- Tombol favorit (indikator UI).
- Nama artis default: CHIEL NEX Esco.

## Cara membuka dan membuat APK
1. Ekstrak ZIP ini.
2. Buka folder `CHIEL_NEX_MUSIC_PLAYER` melalui Android Studio.
3. Tunggu Gradle Sync selesai (perlu internet untuk mengunduh dependency).
4. Pilih **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. APK debug akan berada di `app/build/outputs/apk/debug/app-debug.apk`.

## Catatan
- Project ini adalah source code awal yang dapat dibuka dan dibangun di Android Studio; APK belum dikompilasi di sini.
- Cover saat ini memakai placeholder CHIEL NEX. Dukungan membaca artwork tertanam dari MP3 dan memilih gambar cover khusus dapat ditambahkan pada tahap berikutnya.
- Tombol favorit saat ini hanya mengubah indikator bintang, belum menyimpan daftar favorit.
- Nama lagu diambil dari nama file audio.
- Tidak meminta izin penyimpanan luas; pemilihan file memakai Android Storage Access Framework.

## Build APK otomatis lewat GitHub Actions
1. Buat repository baru di GitHub.
2. Upload seluruh isi folder project ini ke repository.
3. Buka tab **Actions** pada repository.
4. Pilih workflow **Build CHIEL NEX MUSIC PLAYER APK** lalu tekan **Run workflow**.
5. Setelah proses selesai, buka hasil run dan unduh artifact `CHIEL-NEX-MUSIC-PLAYER-debug-apk`.
6. Ekstrak artifact untuk mendapatkan `app-debug.apk`, lalu instal di Android.

Workflow ini menghasilkan APK debug yang belum ditandatangani untuk rilis Play Store.
