# Beberes

Aplikasi Android untuk beres-beres foto, video, dan audio lewat **Kartu Keputusan** (grouping), bukan list mentah. On-device, tanpa iklan, hapus selalu lewat Trash.

Dokumen: [docs/DECISIONS.md](docs/DECISIONS.md), [docs/MVP_SPEC.md](docs/MVP_SPEC.md).

## Build
Syarat: JDK 17, Android SDK (platform 34, build-tools 34).

```
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug      # app/build/outputs/apk/debug
.\gradlew.bat assembleRelease    # APK kecil (R8), ±1.5 MB
adb install -r app\build\outputs\apk\debug\app-debug.apk
```
`local.properties` (berisi `sdk.dir`) dibuat sendiri dan tidak di-commit.

## Status
Scaffold awal: izin media, scan MediaStore ke Room, Home menampilkan statistik per tipe dan folder terbesar.

## Changelog
- **0.14 (Sprint 14):** 5 palet warna baru (Ocean Indigo, Terracotta Cream, Forest Sage, Amethyst Plum, Monochrome Ink, plus Teal Slate) + Mode Tampilan (Sistem/Terang/Gelap) dengan live preview instan di menu Preferensi. Release APK 2.22 MB (+0.02 MB).
- **0.13 (Sprint 13):** scan seluruh file non-media (.pdf/.docx/.zip/.apk) via izin opsional MANAGE_EXTERNAL_STORAGE (FileScanner + FileProvider), kartu Dokumen/Arsip & APK/Semua dokumen & file lain, hapus aman pakai dialog konfirmasi, Trash 'Pilih semua' floating overlay persis seperti Mode swipe. Release APK 2.20 MB (+0.02 MB).
- **0.12 (Sprint 12):** sisa ruang HP (StatFs) di Distribusi media, ikon api LocalFireDepartment, tombol Scan/Analisis/Duplikat 2 baris, 'Pulihkan' di Trash, Screenshot pindah ke Sumber folder, tombol 'Mode swipe' floating bottom-center. Release APK 2.18 MB (+0.00 MB).
- **0.11 (Sprint 11):** ThumbCache in-memory (scroll mulus), scope duplikat default Semua & pindah ke menu Atur ambang, kartu hari ini pakai CalendarToday + ukuran & 🔥 hari berurutan, Trash floating 'Pilih semua' + sort, reorder Beresin 5 menit + section kategori (Rekomendasi/Sumber/Semua), ikon & label baru + tambah Semua media + Video besar >20 MB. Release APK 2.18 MB (+0.01 MB).
- **0.10 (Sprint 10):** revamp UI modern (light/dark theme teal-slate, donut chart, pill bars, kartu ikon), Google Material Rounded Icons, font Plus Jakarta Sans (offline). Release APK 2.17 MB (+0.38 MB).
- **0.9 (Sprint 9):** tombol 'Lihat asli' (pembanding) juga muncul di dialog preview grid + fix query SQL exactDupKeepers, tombol Trash 'Hapus permanen' -> 'Hapus', dialog 'Atur ambang deteksi' (buram/gelap/mirip dHash + recluster instan).
- **0.8 (Sprint 8):** kontrol video full-width (nyaman di portrait & landscape, -5d/Putar-Jeda/+5d), preview item di layar Trash (ketuk = preview, tahan = pilih), info pembanding + tombol 'Lihat asli' untuk duplikat & foto mirip.
- **0.7 (Sprint 7):** near-duplicate foto (dHash 64-bit + auto-pilih paling tajam), kartu Video boros ukuran (>20 Mbps).
- **0.6 (Sprint 6):** preview bawaan foto/video/audio (tanpa library tambahan), histori harian per tanggal di Home, docs/TODO.md.
- **0.5 (Sprint 5):** animasi swipe & Trash lebih mulus (+ haptic, pegas, animasi grid & thumbnail), layar Trash (lihat/kembalikan/hapus permanen), pie chart Storage Story, statistik dibebaskan permanen.
- **0.4 (Sprint 4):** filter scan duplikat, analisis foto (buram/gelap), alasan per item di swipe, mode 'Beresin 5 menit'.
- **0.3 (Sprint 3):** duplikat exact (SHA-1, cache), deteksi screenshot & rekam layar lebih akurat, mode swipe (kiri Trash, kanan Simpan), reset keputusan Simpan.
- **0.2 (Sprint 2):** preview (ketuk), multi-select (tahan), Trash batch + Undo, statistik harian + total.
- **0.1 (Sprint 1):** kartu grup, filter waktu, sort, batch 50/100/500/semua, thumbnail grid.












