# Beberes — To-Do & Roadmap

Satu tempat buat mantau apa yang sudah beres, apa yang berikutnya, dan apa yang masuk backlog.

## Selesai (v0.1 – v0.14)
- [x] **0.0 Scaffold:** Kotlin + Compose, Room, scanner `MediaStore` (image, video, audio), izin `READ_MEDIA_*`
- [x] **0.1 Sprint 1:** Kartu Keputusan (grup), filter waktu, sort (Tanggal/Nama/Ukuran), batch 50/100/500/Semua, grid thumbnail
- [x] **0.2 Sprint 2:** Preview, multi-select (tahan), Trash batch + Undo, statistik harian + total
- [x] **0.3 Sprint 3:** Duplikat exact (SHA-1 + cache), deteksi screenshot & rekam layar lebih akurat, mode swipe (kiri Trash, kanan Simpan), reset keputusan Simpan
- [x] **0.4 Sprint 4:** Filter scan duplikat (Gambar & Video / Audio / Semua), analisis foto (buram & terlalu gelap), alasan per item di swipe, mode **Beresin 5 menit**, ambang file besar 15 MB & video besar 150 MB
- [x] **0.5 Sprint 5:** Animasi swipe & grid lebih mulus (+ haptic, pegas, scale), layar Trash (lihat/kembalikan/hapus permanen), pie chart Storage Story, statistik ruang bebas permanen
- [x] **0.6 Sprint 6:** Preview bawaan ringan (foto, video, audio — 0 library tambahan), histori harian per tanggal (expandable di Home), `docs/TODO.md`
- [x] **0.7 Sprint 7:** Near-duplicate foto (**dHash 64-bit** + auto-pilih paling tajam sebagai keeper), kartu **Video boros ukuran (>20 Mbps)**
- [x] **0.8 Sprint 8:** Kontrol video full-width (nyaman di portrait & landscape, -5d/Putar-Jeda/+5d), **preview item di halaman Trash** (ketuk = preview, tahan = pilih), tampilkan **pembanding/asli** untuk duplikat exact & foto mirip + tombol **Lihat asli**
- [x] **0.9 Sprint 9:** Tombol **Lihat asli** (pembanding) juga muncul di dialog preview grid & fix query SQL `exactDupKeepers`, tombol Trash `"Hapus permanen"` → `"Hapus"`, dialog **Atur ambang deteksi** (slider buram/gelap/mirip dHash + recluster instan)
- [x] **0.10 Sprint 10:** Revamp UI modern (light & dark theme, teal/slate palette, donut chart, pill bars, rounded cards), **Google Material Rounded Icons**, font **Plus Jakarta Sans** (offline)
- [x] **0.11 Sprint 11:** In-memory **`ThumbCache`** (scroll mulus), default scan duplikat **Semua** + pindah scope ke menu **Atur ambang**, kartu hari ini pakai `CalendarToday` + pill baru + kolom **ukuran** & **🔥** di histori hari berurutan, Trash **floating "Pilih semua"** + sort, **Beresin 5 menit** di atas Kategori media, kategori terbagi (**Rekomendasi / Sumber folder / Semua media**), ikon & label baru (`Weight`, `FolderCopy`, `VideoLibrary`, `PhotoLibrary`, `ContentCopy`, `FileCopy`), tambah **Semua media**, hapus Video boros ukuran (Video besar jadi `>20 MB`)
- [x] **0.12 Sprint 12:** Tampilkan **ruang kosong HP** (`StatFs`) di Distribusi Media, ikon api pakai Material Icon **`LocalFireDepartment`**, tombol Scan/Analisis/Duplikat jadi **2 baris** (ikon di atas, label di bawah), `"Kembalikan"` → **`"Pulihkan"`** di Trash, **Screenshot** pindah ke **Sumber folder**, tombol **Mode swipe** jadi **floating bottom-center** di semua menu detail
- [x] **0.13 Sprint 13:** Scan **seluruh file non-media** (`.pdf`, `.docx`, `.zip`, `.apk`, dll.) via izin opsional `MANAGE_EXTERNAL_STORAGE` (`FileScanner` + `FileProvider`), kartu **Dokumen (PDF/Office)**, **Arsip & APK**, **Semua dokumen & file lain**, duplikat & hapus aman (dialog konfirmasi untuk file non-media), Trash **"Pilih semua"** floating overlay persis seperti **Mode swipe**
- [x] **0.14 Sprint 14:** **5 palet warna baru** (**Ocean Indigo**, **Terracotta Cream**, **Forest Sage**, **Amethyst Plum**, **Monochrome Ink**, plus **Teal Slate**) + pilihan **Mode Tampilan** (**Sistem / Terang / Gelap**) dengan **live preview instan** di menu Preferensi (`SettingsDialog`)

## Berikutnya (kandidat sprint 14+)
- [ ] **Skor confidence numerik** per item & urutan otomatis paling yakin sampah
- [ ] **Keystore rilis pribadi** (ganti debug signing key sebelum APK dibagikan)
- [ ] **WorkManager** scan background incremental saat charging
- [ ] **Klasifikasi konten on-device (ML ringan)**: meme, struk, dokumen, foto tidak sengaja (v1.2)
- [ ] **WhatsApp Cleaner mode** (v2)

## Backlog (ditunda)
- [ ] Natural language search
- [ ] Compress (foto dulu, video belakangan)
- [ ] Reminder / auto-rule bulanan
- [ ] Face-based detection
- [ ] Indikator backup Google Photos / Drive
- [ ] Monetisasi (tetap tanpa iklan)

## Di luar scope / Dibatalkan
- ~~Smart Archive~~
- ~~Iklan~~
- Family/Shared mode (ditunda/skip dulu)
- Desktop (belum)
