# Catatan Minggu 07: Koleksi

## Yang saya kerjakan

Mengisi empat method `JadwalPeminjaman` yang sebelumnya TODO: `bentrok(baru)`, `semuaUrutMulai()`, `perAset()`, dan `hapus(id)`. Kode ditulis dengan perulangan biasa dan `removeIf`, lalu diringkas karena versi awal terlalu panjang.

Saya memutuskan batas bentrok: peminjaman yang selesai tepat saat peminjaman lain mulai pada aset yang sama tidak dianggap bentrok. Alasannya dicatat di A-01 pada `docs/asumsi.md`, dan tesnya ada di `BatasBentrokTest` (aset R-1, peminjaman 13:00-15:00 lalu 15:00-17:00, hasilnya `isFalse()`).

## Keputusan desain

* Dua peminjaman dianggap bentrok jika kode asetnya sama dan rentang waktunya tumpang tindih dengan aturan `[mulai, selesai)`.
* `bentrok()` tidak memeriksa status peminjaman; semua yang ada di jadwal dihitung. Ini bisa ditinjau lagi di minggu 9 sesuai aturan bisnis.
* `semuaUrutMulai()` mengurutkan salinan dengan `Comparator.comparing(Peminjaman::getMulai)`, sehingga daftar internal tidak berubah urutannya.
* `perAset()` memakai `LinkedHashMap` dengan kode aset sebagai kunci.
* `hapus(id)` memakai `removeIf` dan hasilnya langsung dikembalikan sebagai boolean.
* Tes batas bentrok saya buat satu saja.

## Hal yang saya pahami

Dua peminjaman dianggap bentrok kalau asetnya sama dan waktunya saling tumpang tindih. Kalau satu
peminjaman selesai tepat saat yang lain mulai (misalnya 15:00), itu hanya bersentuhan, jadi tidak
bentrok. `List` dipakai untuk menyimpan semua peminjaman secara berurutan. `Map` dipakai untuk
mengelompokkan peminjaman berdasarkan kode aset. `Comparator` dipakai untuk menentukan aturan
pengurutan, yaitu berdasarkan waktu mulai.

## Kendala

Kendala terbesar saya adalah memahami apa yang diminta tugas minggu ini. Saya juga masih belum terbiasa memakai pemograman java untuk membuat program. Untuk mengatasinya, saya meminta AI menjelaskan dan membatu saya.
## Penggunaan AI

* Alat yang dipakai: Claude.
* Bagian yang dibantu AI: implementasi empat method `JadwalPeminjaman`,`BatasBentrokTest, draf `minggu07.md`.
* Prompt utama:
   1. bantu saya memahami tugas minggu 7 dari kode proyek.
   2. Memastikan batas bentrok sudah benar.
   3. Menyusun `BatasBentrokTest` dengan kode yang lebih simple.
* Yang saya ubah atau tolak dari saran AI, dan alasannya: saya menolak 8 tes batas bentrok dan memilih satu tes dengan pola kode saya sendiri, karena syarat 8 tes baru berlaku di minggu 10. Saya juga meminta kode diringkas dan mengganti jam pada tes (13:00-15:00 dan 15:00-17:00).