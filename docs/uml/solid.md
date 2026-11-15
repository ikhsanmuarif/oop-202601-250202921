# Prinsip SOLID di kode AsetPinjam

Dua prinsip yang saya tunjukkan: **Open/Closed Principle (OCP)** dan **Dependency Inversion Principle (DIP)**.
Semua rujukan kelas di bawah mengacu ke kode di `core/src/main/java/id/ac/upb/asetpinjam/`
dan ke diagram `class-denda-factory` serta `class-dao-exception`.

## 1. Open/Closed Principle (OCP): terbuka untuk perluasan, tertutup untuk perubahan

**Kelas:** `AturanDenda` (interface), `DendaFlat`, `DendaProgresif`, `LayananDenda`.

Cara menghitung denda keterlambatan dipisahkan ke interface `AturanDenda` dengan satu method
`hitung(Aset, int)`. Saat ini ada dua aturan, `DendaFlat` (denda tetap per hari) dan `DendaProgresif`
(denda bertambah setelah hari ke-7). `LayananDenda` menerima `AturanDenda` lewat konstruktor, sehingga
kelas ini tidak tahu aturan mana yang dipakai. Bila kampus menginginkan aturan baru, misalnya denda
dengan batas maksimum, cukup dibuat kelas baru yang mengimplementasikan `AturanDenda`. Kode
`LayananDenda`, `DendaFlat`, dan `DendaProgresif` tidak perlu disentuh, dan itu yang membuat
pengembangan lebih aman: kode lama yang sudah teruji tidak ikut berubah.

OCP juga tampak pada hierarki `Aset`. `Laptop` dan `AlatLab` meng-override `hitungDenda()`
(masing-masing 2x dan 4x tarif dasar) sambil memanggil `super.hitungDenda()`, dan `Ruang` memakai
perilaku bawaan. Jenis aset baru dapat ditambahkan sebagai subclass tanpa mengubah `Aset`,
`KatalogAset`, ataupun `DendaFlat`, karena semuanya hanya memakai tipe `Aset`.

## 2. Dependency Inversion Principle (DIP): bergantung pada abstraksi, bukan implementasi

**Kelas:** `JdbcPeminjamanDAO`, `AsetDAO`, `PeminjamanDAO`, `JdbcAsetDAO`.

`JdbcPeminjamanDAO` memerlukan data aset, tetapi field-nya bertipe interface `AsetDAO`, bukan
`JdbcAsetDAO`, dan objeknya diberikan lewat konstruktor. Sumber koneksi database juga tidak dibuat di
dalam kelas, melainkan diterima sebagai `Supplier<Connection>`. Akibatnya `JdbcPeminjamanDAO` tidak
terikat pada JDBC untuk aset. Pada pengujian, `AsetDAO` dapat diganti dengan tiruan di memori tanpa
database sungguhan, jadi testability meningkat. Penyimpanan juga dapat diganti (misalnya ke JPA)
cukup dengan membuat kelas baru yang mengimplementasikan `PeminjamanDAO`.

## Keterbatasan yang saya sadari

- `Aset.hitungDenda()` masih memanggil `Varian.aktif()` secara statis. Itu ketergantungan langsung ke
  kelas konkret dan menyimpang dari DIP. Kelas `Varian` disediakan dosen dan tidak boleh diubah,
  jadi saya membiarkannya.
- Pada kode saat ini `LayananDenda` baru memiliki tanda tangan konstruktor `LayananDenda(AturanDenda)`;
  isi field dan method-nya masih TODO minggu 10. Penyuntikan lewat konstruktor sudah terlihat
  dari tanda tangan itu, tetapi belum dari implementasinya.
