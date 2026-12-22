# Beberes: MVP Spec, User Flow, Arsitektur & Skema DB

## 1. Prinsip produk
1. Jangan tampilkan list mentah. Tampilkan **Kartu Keputusan** (grup + jumlah + ukuran + aksi).
2. Semua proses **on-device**. Tidak ada upload.
3. **Tidak ada hapus permanen tanpa konfirmasi**. Hapus = Trash dulu (30 hari).
4. Bias konservatif: lebih baik melewatkan sampah daripada menghapus kenangan.

## 2. Scope MVP (4-6 minggu)
| Fitur | Detail |
|---|---|
| Scan media | MediaStore: image, video, audio. Incremental (pakai `DATE_MODIFIED` / `GENERATION_MODIFIED`) |
| Sort | Date, Name, Size (asc/desc) |
| Grouping | Folder/sumber (Camera, Screenshots, WhatsApp, Download), waktu (bulan ini, 3 bln, tahun lalu, lebih lama), ukuran (>100MB, >500MB, >1GB) |
| Detector | Screenshot (heuristik), exact duplicate (hash), video besar |
| Batch | Show 50 / 100 / 500 / Semua (dengan peringatan) |
| Trash | `MediaStore.createTrashRequest` (API 30+), fallback internal |
| Stats | Total storage, potensi hemat, progres |

Di luar MVP: blur, near-duplicate, ML, swipe mode, compress, NL search.

## 3. User flow
```mermaid
flowchart TD
  A[Onboarding + izin media] --> B[Scan awal + progress]
  B --> C[Home: Kartu Keputusan]
  C --> D[Detail grup]
  D --> E{Aksi}
  E -->|Review 50/100/500| F[Grid + select]
  E -->|Hapus semua di grup| G[Preview strip + konfirmasi]
  E -->|Skip / Jangan tanya lagi| C
  F --> H[Konfirmasi OS batch]
  G --> H
  H --> I[Trash 30 hari + Undo]
  I --> J[Ringkasan: GB dibebaskan]
  J --> C
```

### Home
- Header: "Storage terpakai X GB. Potensi hemat Y GB."
- Daftar kartu, diurutkan berdasarkan **GB yang bisa dihemat x confidence**.
- Tiap kartu: ikon, judul, jumlah item, ukuran, 4 thumbnail, tombol `Review 100` `Filter waktu` `Skip`.

### Detail grup
- Chip filter: Bulan ini | 3 bulan | Tahun lalu | >1 tahun | Semua.
- Chip batch: 50 | 100 | 500 | Semua.
- Sort: Date / Name / Size.
- Grid dengan Paging 3, multi-select, "Pilih semua yang tampil".
- Alasan per item (long-press): "Duplikat dari IMG_2031.jpg".

## 4. Arsitektur
```
app/
  core/       (model, util, dispatcher)
  data/       (MediaStoreSource, Room, repositories)
  domain/     (usecase, Detector interface, scoring)
  detectors/  (ScreenshotDetector, ExactDuplicateDetector, LargeVideoDetector)
  worker/     (ScanWorker, AnalyzeWorker via WorkManager)
  ui/         (Compose: home, group, settings; ViewModel)
```
Pipeline: `ScanWorker` (MediaStore -> `media_item`) -> `AnalyzeWorker` (jalankan tiap `Detector` -> `media_tag`) -> `GroupBuilder` (query Room -> kartu).

```kotlin
interface Detector {
    val id: String
    suspend fun analyze(item: MediaItem): DetectionResult? // tag, confidence, reason
}
```

## 5. Skema Room
```sql
media_item(
  id INTEGER PK,            -- MediaStore _ID
  uri TEXT, type TEXT,      -- image|video|audio
  name TEXT, folder TEXT, mime TEXT,
  size INTEGER, width INT, height INT, duration_ms INT,
  date_taken INT, date_modified INT, generation INT,
  hash TEXT NULL,           -- exact dup
  is_favorite INT, is_trashed INT, last_scanned INT
)
media_tag(
  item_id INT FK, detector TEXT, tag TEXT,
  confidence REAL, reason TEXT, PRIMARY KEY(item_id, detector, tag)
)
user_decision(
  item_id INT PK, decision TEXT,   -- keep|skip|trashed
  decided_at INT
)
dup_group(group_id INT, item_id INT, is_keeper INT)
```
Index: `(type, date_taken)`, `(folder)`, `(size)`, `(hash)`.

## 6. Heuristik MVP
- **Screenshot**: path mengandung `Screenshots`/`Screenshot`, atau nama `Screenshot_*`, atau EXIF kamera kosong dan resolusi = resolusi layar.
- **Exact dup**: kelompokkan `size` dulu, lalu hash (xxHash/SHA-1) hanya untuk size yang sama.
- **Video besar**: `size > 200MB` atau `bitrate` tinggi dan `duration` pendek.
- **WhatsApp**: path `WhatsApp/Media/*`.

## 7. Perlindungan (sentimental shield)
Tidak pernah masuk rekomendasi: favorit, item di album buatan user, item < 7 hari terakhir.

## 8. Risiko
| Risiko | Mitigasi |
|---|---|
| Izin Play Store | Hanya `READ_MEDIA_*`, jangan `MANAGE_EXTERNAL_STORAGE` |
| Partial access (A14) | Tampilkan banner "scan terbatas" |
| Scan lambat | Incremental + background + cache |
| Salah hapus | Trash, undo, preview, tanpa auto-delete |

## 9. Milestone
1. Minggu 1: project, izin, ScanWorker, Room.
2. Minggu 2: sort + grouping folder/waktu/ukuran, Home kartu.
3. Minggu 3: detail grup, paging, batch 50/100/500.
4. Minggu 4: detector screenshot + exact dup + video besar.
5. Minggu 5: trash/undo, stats.
6. Minggu 6: polish, beta tertutup 10-20 orang.
