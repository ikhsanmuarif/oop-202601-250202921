# Catatan Minggu 5

## Ringkasan pekerjaan

Minggu ini saya belajar kapan sebuah konsep sebaiknya dibuat sebagai abstract class dan kapan sebagai interface. Di proyek Aset-Pinjam, `Aset` saya ubah menjadi kelas abstrak, method `bisaDipinjam()` saya isi, lalu saya buat dua cara menghitung denda: `DendaFlat` dan `DendaProgresif`. Keduanya mengimplementasikan `AturanDenda`, jadi kode yang memanggilnya cukup memakai satu cara yang sama tanpa peduli rumus mana yang berjalan di belakangnya.

## Pilihan desain dan alasannya

- **`Aset` abstract class.** Kelas ini menyimpan kode, nama, status, dan kondisi yang dimiliki semua aset, jadi cocok sebagai induk bersama. Karena yang nyata dipinjam adalah `Ruang`, `Laptop`, atau `AlatLab`, `Aset` sendiri tidak perlu bisa dibuat langsung.
- **`DapatDipinjam` dan `AturanDenda` tetap interface.** Keduanya hanya menyatakan "apa yang bisa dilakukan", tanpa data, sehingga kelas yang tidak berhubungan pun bisa memakainya.
- **`hitungDenda` abstract.** Setiap jenis aset punya aturan denda sendiri, jadi `Aset` tidak lagi memberi rumus bawaan dan subclass wajib menulisnya.
- **Syarat `bisaDipinjam()`.** Aset hanya bisa dipinjam jika statusnya `TERSEDIA` dan kondisinya bukan `RUSAK_BERAT`. Jika kondisinya `RUSAK_RINGAN` tetapi status `TERSEDIA`, aset masih boleh dipinjam.
- **`DendaFlat`.** Langsung mengembalikan nilai `aset.hitungDenda(hari)` tanpa diubah.
- **`DendaProgresif`.** Sampai hari ke-7 nilainya sama dengan flat. Setelah itu, setiap hari di atas 7 menambah 50% dari denda flat, dengan rumus `flat + flat × (hari − 7) / 2`. Misalnya tarif 1.000 per hari: hari ke-7 = 7.000, hari ke-10 = 25.000, hari ke-30 = 375.000. Rumus ini memenuhi syarat tes: 0 hari = 0, tidak pernah lebih murah dari flat, tidak pernah turun, dan di hari ke-30 lebih mahal dari flat. Alasan dan rumusnya dicatat di A-xx pada `docs/asumsi.md`.

## Masalah yang ditemui

Setelah `hitungDenda` menjadi abstract, `Aset` tidak punya isi untuk method itu lagi. Akibatnya, subclass tidak boleh lagi memanggil `super.hitungDenda()` seperti pada minggu 4. Pemanggilan `super(kode, nama)` di constructor tetap dipakai dan tidak terpengaruh.

## Penggunaan AI

- **Alat:** Claude.
- **Dibantu untuk:** menulis isi `bisaDipinjam()`, menjadikan `Aset` abstract, mengimplementasikan `DendaFlat` dan `DendaProgresif`, serta mengusulkan rumus denda progresif.
- **Prompt utama (ringkasan topik):**
  1. Meminta Claude membaca dokumen minggu 5 dan menjelaskanya, dengan melampirkan `Aset.java`, `DendaFlat.java`, dan `DendaProgresif.java`.
- **Saran AI yang saya ubah atau tolak, beserta alasan:**
- **Hal yang sekarang lebih saya pahami:** Sekarang saya lebih paham kenapa Aset dibuat abstract class.