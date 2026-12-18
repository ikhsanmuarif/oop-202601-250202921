# Catatan Minggu 11: Persistensi Data (DAO dan JDBC)

## Yang saya kerjakan

Pada minggu ini saya menghubungkan objek domain Java dengan database **PostgreSQL 16** melalui JDBC. Saya melengkapi `JdbcAsetDAO` (`core/src/main/java/id/ac/upb/asetpinjam/dao/JdbcAsetDAO.java`) untuk operasi `simpan`, `cariByKode`, `semua`, `perbarui`, dan `hapus`, serta `JdbcPeminjamanDAO` (`core/src/main/java/id/ac/upb/asetpinjam/dao/JdbcPeminjamanDAO.java`) untuk `simpan`, `cariById`, dan `perbaruiStatus`.

saya menyiapkan file `.env` di root proyek, menyalakan container PostgreSQL dengan `docker compose up -d`, memuat variabel `DB_URL`, `DB_USER`, dan `DB_PASSWORD` di PowerShell, lalu menjalankan pengujian `Minggu11DaoTest` hingga berhasil.

![bukti uji](/catatan/assets/Screenshot%202026-12-18%20141550.png)


DB_PASSWORD adalah kata sandi lokal PostgreSQL untuk user database asetpinjam, misalnya:
```env
DB_PASSWORD=kunci-stang-motor
```


## Keputusan desain

- **Pemetaan Single Table pada `aset`:** Seluruh jenis aset (`RUANG`, `LAPTOP`, `ALAT_LAB`) dipetakan ke satu tabel `aset` sesuai `sql/schema.sql`. Kolom spesifik milik jenis lain diisi `NULL` bertipe SQL memakai `ps.setNull(..., Types.INTEGER / Types.VARCHAR)` lewat helper `isiAtributAset` agar tidak ada duplikasi antara `simpan` dan `perbarui`.
- **Pembuatan objek lewat `AsetFactory`:** Method `petakanAset` membaca baris `ResultSet` dan membentuk objek `Ruang`, `Laptop`, atau `AlatLab` melalui `AsetFactory.buat(...)`, kemudian memulihkan `status` dan `kondisi` dengan `setStatus` dan `setKondisi`.
- **JOIN `peminjam` dan pemulihan status peminjaman:** Pada `JdbcPeminjamanDAO.cariById`, data `peminjam` diambil lewat `JOIN peminjam` dan ditampung sementara di record privat `BarisPeminjaman` sehingga koneksi query pertama tertutup sebelum memanggil `asetDao.cariByKode(...)`. Status dipulihkan dengan `setStatusDariPenyimpanan(...)` (bukan `ubahStatus`) karena data berasal dari penyimpanan.
- **Validasi duplikasi dan kontrak peminjam:** Penolakan kode ganda diserahkan ke constraint primary key PostgreSQL yang menghasilkan `SQLException` lalu dibungkus menjadi `DataAksesException`, dan `simpan` pada `JdbcPeminjamanDAO` mengasumsikan data `peminjam` dan `aset` sudah tersedia di database sesuai kontrak `PeminjamanDAO`.

## Kendala

- Saat pertama kali menjalankan `Minggu11DaoTest`, seluruh 10 tes berstatus `Skipped: 10` karena anotasi `@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")` melewatkan tes bila `DB_URL` belum diatur di jendela PowerShell yang aktif, meskipun `.env` sudah ada.
- Selain itu, Docker Desktop perlu dinyalakan lebih dulu dan file `.env` harus berada di folder root (sejajar dengan `docker-compose.yml`), bukan di dalam folder `sql/`. Kendala teratasi setelah menyalakan Docker Desktop, menaruh `.env` di root, dan memuat variabelnya ke sesi PowerShell sebelum menjalankan `mvn`.

## Penggunaan AI

- **Alat yang dipakai:** Antigravity (Gemini 4 Hydrogen)
- **Bagian yang dibantu AI:** Implementasi `JdbcAsetDAO` dan `JdbcPeminjamanDAO`,diagnosis penyebab `Minggu11DaoTest` berstatus `Skipped: 10`.
- **Prompt utama:** `"bantu saya jelaskan materiminggu 11"`.
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** saya memilih tes database sendiri
- **Satu hal yang saya pahami lebih baik sekarang:** `PreparedStatement` memisahkan perintah SQL dari nilai input sehingga aman dari SQL injection.
