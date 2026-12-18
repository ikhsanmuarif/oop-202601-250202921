# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

# Asumsi

## A-01 (Minggu 7): batas waktu bentrok

**Pertanyaan:** jika satu peminjaman selesai tepat saat peminjaman lain mulai pada aset yang sama
(misalnya 13:00-15:00 dan 15:00-17:00), apakah keduanya bentrok?
**Keputusan:** tidak bentrok.
**Alasan:**
1. dua peminjaman pada aset yang sama bentrok jika
`mulaiBaru < selesaiLama` dan `mulaiLama < selesaiBaru`. Jika hanya bersentuhan di ujung waktu,
salah satu perbandingan bernilai false, sehingga tidak bentrok.
2. Pada pukul 15:00 peminjam pertama sudah selesai, jadi aset sudah bebas dan boleh langsung dipakai.
3. Aset dapat dipakai bergantian tanpa jeda yang dipaksakan.

**Dampak:** peminjam harus mengembalikan aset tepat waktu. Keterlambatan ditangani oleh denda, bukan
oleh aturan bentrok.

**Tes:** `BatasBentrokTest` (`core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/`).

## A-02 (Minggu 5 & 10): pembulatan hari keterlambatan dan rumus denda progresif

- **Pertanyaan:** Bagaimana denda dihitung bila terlambat 1 menit atau 25 jam (karena `hitungDenda` hanya menerima `int` hari bulat), dan bagaimana rumus `DendaProgresif`?
- **Keputusan:** Durasi keterlambatan > 0 dibulatkan ke atas per kelipatan 24 jam sebelum memanggil `hitungDenda` (terlambat 1 menit = 1 hari, terlambat 25 jam = 2 hari). Untuk `DendaProgresif`, keterlambatan 0–7 hari sama dengan `DendaFlat`, dan hari ke-8 ke atas menambah penalti sebesar `aset.hitungDenda(hariTerlambat - 7)`.
- **Alasan:** Pembulatan ke atas mendorong ketepatan waktu pengembalian tanpa perlu mengubah tipe parameter `int hariTerlambat` pada kontrak `Aset` dan `AturanDenda`. Tambahan progresif setelah hari ke-7 menjaga beban denda tetap adil di minggu pertama lalu meningkat signifikan untuk keterlambatan panjang.
- **Dampak ke kode:** `Aset.hitungDenda`, `DendaFlat.hitung`, `DendaProgresif.hitung`, `LayananDenda.hitung`.
- **Tes yang membuktikan:** `PatternMinggu10Test` (`core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/`).

## A-03 (Minggu 10): peminjam meminjam aset yang sama dua kali di hari yang sama

- **Pertanyaan:** Bolehkah satu peminjam meminjam aset yang sama dua kali pada hari yang sama?
- **Keputusan:** Boleh, selama kedua rentang waktu peminjaman tidak tumpang tindih (tidak bentrok).
- **Alasan:** Aturan bentrok pada `JadwalPeminjaman.bentrok` hanya memeriksa kesamaan kode aset dan irisan rentang waktu `[mulai, selesai)`. Jika sesi pertama sudah selesai dan aset tersedia kembali pada sesi lain di hari yang sama, tidak ada alasan teknis untuk melarang peminjam yang sama mengajukan sesi berikutnya.
- **Dampak ke kode:** `JadwalPeminjaman.bentrok`, `JadwalPeminjaman.ajukan`.
- **Tes yang membuktikan:** `PatternMinggu10Test` (`core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/`).

## A-04 (Minggu 10): tanggung jawab kerusakan aset tanpa saksi

- **Pertanyaan:** Siapa menanggung biaya bila kondisi aset saat kembali lebih buruk dan tidak ada saksi?
- **Keputusan:** Peminjam terakhir yang tercatat meminjam aset bertanggung jawab atas penurunan kondisi aset yang ditemukan saat pemeriksaan pengembalian oleh petugas.
- **Alasan:** Petugas mencatat kondisi awal sebelum serah terima (`Aset.getKondisi`). Jika kondisi memburuk saat pengembalian (`Aset.setKondisi`), peminjam terakhir adalah pihak yang memegang kendali fisik aset pada periode tersebut.
- **Dampak ke kode:** `Aset.getKondisi`, `Aset.setKondisi`, `Aset.bisaDipinjam`.
- **Tes yang membuktikan:** `PatternMinggu10Test` (`core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/`).

## A-05 (Minggu 10): pengajuan disetujui tetapi aset rusak sebelum serah terima

- **Pertanyaan:** Apa yang terjadi pada pengajuan yang sudah berstatus `DISETUJUI` bila aset dinyatakan rusak sebelum serah terima?
- **Keputusan:** Status aset diubah menjadi `RUSAK` (dan kondisi `RUSAK_BERAT` bila kerusakan berat sehingga `bisaDipinjam()` bernilai `false`), sedangkan peminjaman yang sudah `DISETUJUI` dibatalkan ke status `DIBATALKAN` agar slot jadwalnya terbebas.
- **Alasan:** Aset yang rusak tidak aman atau tidak layak dipinjamkan (`Aset.bisaDipinjam()` harus `false`), dan pembatalan membebaskan kuota laptop peminjam serta jadwal.
- **Dampak ke kode:** `Aset.bisaDipinjam`, `Peminjaman.ubahStatus`, `JadwalPeminjaman.bentrok`.
- **Tes yang membuktikan:** `PatternMinggu10Test` (`core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/`).

## A-06 (Minggu 9 & 10): pembatalan mendadak dan status `DIAJUKAN` ke `DIBATALKAN`

- **Pertanyaan:** Apakah pembatalan mendadak (< 1 jam sebelum mulai) dikenai sanksi, dan bolehkah `DIAJUKAN` langsung berubah menjadi `DIBATALKAN`?
- **Keputusan:** `DIAJUKAN` tidak boleh langsung berpindah ke `DIBATALKAN`; pengajuan yang belum disetujui hanya dapat menjadi `DISETUJUI` atau `DITOLAK` (`StatusTidakSahException` jika dipaksa ke `DIBATALKAN`). Pembatalan hanya berlaku dari `DISETUJUI` ke `DIBATALKAN`, dan pembatalan mendadak dicatat sebagai catatan administratif tanpa denda finansial di model `Peminjaman`.
- **Alasan:** Konsisten dengan mesin status pada `docs/aturan-bisnis.md` dan `Peminjaman.ubahStatus`, serta menjaga agar perhitungan denda tetap terpisah pada `AturanDenda` / `LayananDenda` khusus untuk keterlambatan.
- **Dampak ke kode:** `Peminjaman.ubahStatus`, `StatusTidakSahException`.
- **Tes yang membuktikan:** `PatternMinggu10Test` (`core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/`).

