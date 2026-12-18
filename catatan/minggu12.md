# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan

Pada minggu ini saya menghubungkan model aset dari modul `core` ke REST API Spring Boot di modul `api`. Saya melengkapi `AsetService` (`api/src/main/java/id/ac/upb/asetpinjam/api/aset/AsetService.java`) untuk operasi `buat`, `cari`, `semua`, dan `hapus` menggunakan `AsetFactory` dan `InMemoryAsetRepository`. Saya juga melengkapi endpoint di `AsetController` (`POST /api/aset`, `GET /api/aset`, `GET /api/aset/{kode}`, `DELETE /api/aset/{kode}`) serta menambahkan handler pada `GlobalExceptionHandler` untuk memetakan `AsetTidakDitemukanException` (404) dan `IllegalArgumentException` (400) ke format `KesalahanApi`.

## Keputusan desain

- `AsetController` dibuat hanya menerima HTTP request dan meneruskannya ke `AsetService`.
- `AsetService` memetakan `AsetRequest` menjadi argumen `AsetFactory.buat(...)` sesuai `jenis` melalui helper `ekstrakAtribut`.
- Atribut yang tidak sesuai jenis aset diabaikan, sedangkan `jenis == null` atau `kapasitas == null` (untuk `RUANG`) langsung ditolak dengan `IllegalArgumentException` agar tidak memicu `NullPointerException`.

## Kendala

- Saat menjalankan `mvn -pl api spring-boot:run`, modul `api` sempat gagal me-resolve `asetpinjam-core` dan `asetpinjam-parent` karena belum terpasang di local Maven repository (`.m2`). Masalah selesai setelah menjalankan `mvn -pl core -am install -DskipTests` terlebih dahulu.
- Menjaga agar field opsional `AsetRequest` yang bernilai `null` tetap menghasilkan `IllegalArgumentException` (400) saat dikirim ke `AsetFactory`.

## Penggunaan AI

- **Alat yang dipakai:** Antigravity (Gemini 4 Hydrogen)
- **Bagian yang dibantu AI:** Implementasi `AsetService`, `AsetController`, `GlobalExceptionHandler`, penjelasan cara kerja Maven + Spring Boot.
- **Prompt utama:** "bantu saya memahami tugas minggu 12"
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** Tetap membatasi implementasi pada ruang lingkup minggu 12 (`InMemoryAsetRepository`, tanpa validasi `@Valid` atau fitur minggu 13).
- **Satu hal yang saya pahami lebih baik sekarang:** Dependensi Spring Boot beserta Tomcat tertanam dikelola otomatis oleh Maven lewat `pom.xml`, dan pemisahan Controller–Service–Repository membuat kode HTTP bersih dari logika bisnis.

## Hasil pengujian

Pengujian menghasilkan **BUILD SUCCESS** (`Tests run: 6, Failures: 0, Errors: 0, Skipped: 0`). Server juga dijalankan lokal dan diuji melalui Swagger UI (`http://localhost:8080/swagger-ui.html`).

```powershell
mvn -pl core -am install -DskipTests
mvn -pl api spring-boot:run
```

![Bukti Running Spring Boot](assets/minggu12springboot.png)

---

![Bukti Uji Endpoint Minggu 12](assets/minggu12.png)
