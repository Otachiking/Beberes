# Beberes: Decisions Log

Status: `OK` = final, `CONFIRM` = perlu konfirmasi user, `LATER` = backlog.

## Platform & Distribusi
- OK: Android dulu. Desktop belum.
- OK: Distribusi APK manual (sideload), **tidak ke Play Store** untuk saat ini.
- OK: Tech stack native **Kotlin + Jetpack Compose**, Room, WorkManager, Coil, Paging 3.
- OK: Ukuran app kecil: R8 + resource shrink, arm64 saja, tanpa OpenCV, blur pakai Laplacian sendiri, model ML kecil (opsional/download).
- OK: Dikembangkan di Antigravity IDE (Gradle CLI + adb). Android Studio hanya sesekali untuk profiling.
- OK: Tanda tangan APK dengan keystore yang konsisten agar update menimpa versi lama.

## Izin & Storage
- OK: Jalur utama `MediaStore` + `READ_MEDIA_IMAGES/VIDEO/AUDIO`.
- OK: Tidak memakai `MANAGE_EXTERNAL_STORAGE` untuk fitur inti.
- OK: Hapus lewat `createTrashRequest` (trash sistem, ±30 hari). Tidak ada hapus langsung.
- CONFIRM: Scan duplikat **dokumen** (PDF, DOCX) butuh akses non-media. Lihat bagian "Pertanyaan".

## Prinsip Produk
- OK: Kartu Keputusan, bukan list mentah. Batch 50/100/500/Semua, filter waktu.
- OK: Klasifikasi pakai **tag virtual** di Room, bukan folder fisik. User bisa koreksi tag.
- OK: Semua on-device. Tanpa iklan. Tanpa auto-delete tanpa persetujuan.
- OK: Bias konservatif (lebih baik lolos daripada salah hapus).
- OK: Trash 30 hari + Undo. Tampilkan "Di Trash" dan "Sudah bebas" terpisah, plus "Kosongkan sekarang".
- OK: Scan incremental, cache di Room, background saat charging.
- OK: Mode "Beresin 5 menit": antrean ±30-50 item confidence tertinggi, langsung masuk swipe mode.
- OK: Swipe mode: kiri = Trash, kanan = simpan.

## Sinyal Rekomendasi Hapus
- OK: Konten sementara (OTP, resi, tiket), stale by context.
- OK: Rasio ukuran/nilai (video besar durasi pendek, bitrate tinggi).
- OK: Skor + alasan ditampilkan per item.
- OK: Sentimental shield minimal: favorit diberi label dan konfirmasi ekstra, item < 7 hari tidak direkomendasikan.
- LATER: Face-based.
- LATER: Indikator backup Photos/Drive (sulit, tidak ada API mudah).

## Duplikat
- OK: Exact dup (hash) dan near-dup (pHash) dengan auto-pilih keeper.
- OK: Duplicate audio dan voice note.
- OK: **Menu filter scan duplikat**: All / Image & Video (Recommended) / Audio & Voice Note / Documents.

## Gamifikasi & Visual
- OK: Progress: total GB dibebaskan, total item dibereskan, badge milestone.
- OK: **Jumlah item dibereskan per hari** (wajib).
- OK: Tanpa streak.
- OK: Storage Story pakai **pie chart sederhana** saja.

## Versi
- MVP: scan, sort, grouping (folder/waktu/ukuran), screenshot, exact dup, video besar, Trash, batch, pie chart, progress harian.
- v1.1: blur/low-quality, near-dup, swipe mode, skor + alasan, filter menu duplikat, audio dup.
- v1.2: klasifikasi ML (dokumen, meme, struk).
- v2: WhatsApp Cleaner mode.

## Backlog (Nanti)
- Natural language search
- Compress (foto lalu video)
- Auto-rule dan reminder bulanan/tanggal tertentu (CONFIRM: sebelumnya ingin, sekarang diundur)
- Face-based detection
- Indikator backup Photos/Drive
- Monetisasi

## Dibatalkan / Out of Scope
- Smart Archive: dibatalkan.
- Family/Shared mode: out of scope (CONFIRM arti "skop dulu").
- Desktop: belum.
- Iklan: tidak akan ada.

## Pertanyaan Terbuka
1. Duplikat dokumen: izinkan `MANAGE_EXTERNAL_STORAGE` (opsional, hanya untuk menu dokumen)?
2. Reminder: benar diundur total ke backlog?
3. Family/Shared mode: dicoret atau hanya ditunda?
