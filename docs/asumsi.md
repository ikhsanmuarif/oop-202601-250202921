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
