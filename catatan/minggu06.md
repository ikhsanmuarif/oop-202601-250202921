## Keputusan yang saya ambil

1. **Prinsip SOLID: OCP dan DIP.**
   OCP ditunjukkan oleh `AturanDenda` dengan `DendaFlat`, `DendaProgresif`, dan `LayananDenda`, serta hierarki `Aset`
   (`Laptop` dan `AlatLab` meng-override `hitungDenda`). DIP ditunjukkan oleh `JdbcPeminjamanDAO` yang bergantung pada
   interface `AsetDAO`, bukan pada `JdbcAsetDAO`.
2. **Diagram mengikuti kode saat ini.** `Ruang` tidak meng-override `hitungDenda`, jadi tidak digambar meng-override.
   `LayananDenda` baru memiliki tanda tangan konstruktor (isinya TODO minggu 10), jadi relasinya ke `AturanDenda`
   digambar sebagai dependensi (parameter konstruktor), bukan asosiasi field.
3. **Aggregation, bukan composition,** untuk `JadwalPeminjaman` ke `Peminjaman` dan `KatalogAset` ke `Aset`. Objek
   `Peminjaman` dan `Aset` dibuat di luar wadahnya lalu hanya dimasukkan ke daftar, sehingga tetap ada tanpa wadah itu.
4. **Sequence Diagram memuat tiga skenario** (bentrok, kuota habis, sukses) karena `ajukan()` per Javadoc dapat
   melempar `PeminjamanBentrokException` dan `KuotaHabisException`.

## Kendala dan keterbatasan

- `JadwalPeminjaman.ajukan()` dan `bentrok()` masih TODO (minggu 7 dan 9), sehingga Sequence Diagram saya susun dari
  kontrak di Javadoc dan tanda tangan method, belum dari implementasi. Urutan pemanggilan, terutama pengecekan kuota
  lewat `getJenis()`, perlu dicek ulang setelah kode selesai.
- `Aset.hitungDenda()` memanggil `Varian.aktif()` secara statis. Itu ketergantungan ke kelas konkret dan menyimpang
  dari DIP. `Varian` disediakan dosen dan tidak boleh diubah, jadi saya tidak mengubahnya.
- Class Diagram dibuat satu berkas sehingga ukurannya besar. Gunakan versi SVG dan perbesar saat membaca.

## Penggunaan AI

- **Alat:** Claude (Anthropic).
- **Untuk apa:** membantu menyusun draf Class Diagram, Sequence Diagram, dan `solid.md`
- **Yang saya kerjakan dan periksa sendiri:** membaca ulang kode untuk memastikan diagram benar,
  memilih OCP dan DIP, dan mengubah bagian yang tidak sesuai pemahaman saya.
- **Yang saya pahami:**mengapa OCP memudahkan pengembangan, dan mengapa DIP meningkatkan testability.
