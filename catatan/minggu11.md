# Catatan Minggu 11: Persistensi Data (DAO dan JDBC)

## Yang saya kerjakan

- Mengimplementasikan `JdbcAsetDAO` pada `core/src/main/java/id/ac/upb/asetpinjam/dao/JdbcAsetDAO.java` untuk operasi `simpan`, `cariByKode`, `semua`, `perbarui`, dan `hapus` ke tabel `aset`.
- Mengimplementasikan `JdbcPeminjamanDAO` pada `core/src/main/java/id/ac/upb/asetpinjam/dao/JdbcPeminjamanDAO.java` untuk operasi `simpan`, `cariById`, dan `perbaruiStatus` ke tabel `peminjaman`.

## Keputusan desain

- **Penggunaan `PreparedStatement` dan `try-with-resources`:** Seluruh query memakai parameter `?` (tidak ada penggabungan string SQL dengan input) serta menutup `Connection`
- **Rekonstruksi objek `AsetFactory`:** Method `petakanAset` membaca baris `ResultSet` lalu membuat objek melalui `AsetFactory.buat(...)` dan memulihkan `status` serta `kondisi` dengan `setStatus` dan `setKondisi`.
- **JOIN tabel `peminjam` & pemulihan status peminjaman:** Pada `JdbcPeminjamanDAO.cariById`, data `peminjam` diambil langsung lewat `JOIN peminjam` dan disalin keluar sebelum memanggil `asetDao.cariByKode(...)` agar tidak membuka dua koneksi database bersarang secara bersamaan. Status peminjaman dipulihkan memakai `setStatusDariPenyimpanan(...)` karena data berasal dari penyimpanan, bukan transisi aksi pengguna.

## Kendala

- Pengujian integrasi `Minggu11DaoTest` membutuhkan container PostgreSQL (`docker compose up -d`) dan variabel lingkungan `DB_URL`, `DB_USER`, `DB_PASSWORD`. Jika `DB_URL` belum diatur atau Docker Desktop belum menyala.

## Penggunaan AI

- **Alat yang dipakai:** Antigravity (Gemini 4 Hydrogen)
- **Bagian yang dibantu AI:** Implementasi `JdbcAsetDAO` dan `JdbcPeminjamanDAO` serta penyusunan catatan minggu 11.
- **Prompt utama:** `"bantu saya memahami tugas minggu 11 dengan memberikan penjelasn dari setiap kode"`
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** memastikan penutupan koneksi di `JdbcPeminjamanDAO.cariById` dilakukan sebelum memanggil `asetDao.cariByKode`.
- **Satu hal yang saya pahami lebih baik sekarang:** `PreparedStatement` memisahkan struktur SQL dari nilai input sehingga aman terhadap SQL injection sekaligus memudahkan pengisian nilai `NULL` bertipe SQL lewat `Types`.
