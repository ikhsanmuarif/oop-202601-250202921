# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan

Memberi pesan yang jelas pada konstruktor `PeminjamanBentrokException`, `KuotaHabisException`, dan
`StatusTidakSahException`. Mengisi `Peminjaman.ubahStatus` agar hanya menerima perpindahan status yang sah, dan
`JadwalPeminjaman.ajukan` agar memeriksa bentrok serta kuota laptop sebelum menambahkan peminjaman. 

## Keputusan desain

* DITOLAK dan DIBATALKAN tidak menempati jadwal, karena peminjaman itu tidak akan memakai aset
* DIAJUKAN tidak dihitung dalam kuota laptop, karena aturan hanya menghitung DISETUJUI dan DIPINJAM 
* Pemeriksaan dilakukan sebelum data diubah, sehingga saat exception dilempar status dan jadwal tetap.
* Keterbatasan: kuota hanya diperiksa di `ajukan`, belum diperiksa saat status diubah menjadi DISETUJUI.

## Kendala

Saya sempat bingung file mana yang baru, file mana yang diganti, dan apakah file tes tambahan memang diminta di
`docs/minggu-09.md`. Saya mengatasinya dengan menanyakan hal itu ke AI dan membandingkannya dengan isi dokumen.

## Penggunaan AI

* Alat yang dipakai: Claude.
* Bagian yang dibantu AI: konstruktor tiga exception; `Peminjaman.ubahStatus`; `JadwalPeminjaman.ajukan`,
  `jumlahLaptopAktif`, dan perubahan `bentrok`.
* Prompt utama:
  2. "kerjakan minggu 9 dengan membaca doc minggu9 dan bantu saya supayabisa memahami dari tugas itu".
* Yang saya ubah atau tolak dari saran AI, dan alasannya: saya menolak file tes baru `KeputusanMinggu9Test` dan
  penambahan tes ke `BatasBentrokTest`, karena menurut saya bentuk itu tidak diminta di `docs/minggu-09.md`. Untuk status DITOLAK dan DIBATALKAN, saya memilih opsi tidak menempati jadwal.
* Satu hal yang saya pahami lebih baik sekarang: exception dilempar sebelum data diubah, supaya objek tetap konsisten ketika operasi gagal.