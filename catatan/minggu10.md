# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan

- Melengkapi `AsetFactory.buat` pada `core/src/main/java/id/ac/upb/asetpinjam/factory/AsetFactory.java` untuk membuat objek `Ruang`, `Laptop`, dan `AlatLab` sesuai `JenisAset` dan memvalidasi argumen tidak valid dengan `IllegalArgumentException`.
- Melengkapi `LayananDenda` pada `core/src/main/java/id/ac/upb/asetpinjam/denda/LayananDenda.java` dengan menyimpan `AturanDenda` pada field `final` yang disuntikkan melalui konstruktor (menolak `null`) dan mendelegasikan perhitungan ke `aturan.hitung(aset, hariTerlambat)`.
- Melengkapi keputusan aturan bisnis `A-02` sampai `A-07` di `docs/asumsi.md` agar konsisten dengan kode `Peminjaman`, `JadwalPeminjaman`, `Aset`, dan `DendaProgresif`.
- Menulis 8 unit test buatan sendiri pada `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/PatternMinggu10Test.java`

## Keputusan desain

- **`AsetFactory.buat` (Factory Pattern):** Pembuatan subclass `Aset` dipusatkan pada satu method statis dengan pemisahan privat (`buatRuang`, `buatLaptop`, `buatAlatLab`, dan `wajibJumlahAtribut`). Semua kesalahan input (`jenis == null`, `atribut == null`, jumlah atribut tidak sesuai, angka kapasitas tidak valid, atau nilai `TingkatRisiko` kosong/tidak dikenal) melempar `IllegalArgumentException`.
- **`LayananDenda` (Strategy Pattern):** `LayananDenda` hanya memegang abstraksi `AturanDenda` sehingga strategi denda (`DendaFlat`, `DendaProgresif`, atau aturan baru seperti batas maksimum) dapat ditukar tanpa mengubah `LayananDenda`..
- **Tes paling penting dan alasannya:**
  1. **Tes batas waktu bentrok & status tidak menempati jadwal (`KeputusanBisnisTest`):** Memastikan aturan `[mulai, selesai)` serta status `DITOLAK`/`DIBATALKAN` tidak mengunci jadwal secara keliru, karena kesalahan di logika jadwal langsung berdampak pada seluruh proses peminjaman.
  2. **Tes kuota laptop hanya menghitung `DISETUJUI` dan `DIPINJAM` (`KeputusanBisnisTest`):** Memverifikasi aturan bisnis varian NIM (kuota laptop = 1 untuk digit terakhir `1`) tidak salah menolak pengajuan berstatus `DIAJUKAN`.
  3. **Tes perpindahan status saat gagal (`KeputusanBisnisTest`):** Memastikan transisi tidak sah (seperti `DIAJUKAN -> DIBATALKAN`) melempar `StatusTidakSahException` tanpa mengubah status sebelumnya.
  4. **Tes Factory & Strategy dengan input valid dan tidak valid (`PatternMinggu10Test`):** Menjamin `AsetFactory` menolak atribut cacat sejak awal dan `LayananDenda` bekerja polimorfik terhadap berbagai implementasi `AturanDenda`.

## Kendala

- Memastikan seluruh kontrak input tidak valid di `AsetFactory.buat` melempar `IllegalArgumentException` (bukan `NullPointerException`), termasuk saat `atribut` atau nilai di dalamnya bernilai `null`.

## Penggunaan AI

- **Alat yang dipakai:** Antigravity (Gemini 4 Hydrogen)
- **Bagian yang dibantu AI:** Membaca seluruh kode proyek, mengimplementasikan `AsetFactory.buat` dan `LayananDenda`, melengkapi `docs/asumsi.md` (`A-02` s.d. `A-07`), serta menulis unit test di `PatternMinggu10Test.java`.
- **Prompt utama:** `"baca dulu semua file, lalu berikan saya langkah-langkah pengerjaanya dengan penjelasanyang jelas"`
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** Memastikan file `BatasBentrokTest.java` yang sudah ada dari minggu 7 tetap dipertahankan tanpa diubah.
- **Satu hal yang saya pahami lebih baik sekarang:** pola Strategy memudahkan pergantian algoritma lewat konstruktor, dan unit test mandiri membantu memverifikasi kasus batas serta keputusan aturan bisnis secara langsung.
