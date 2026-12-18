# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan

Pada minggu ini saya melengkapi validasi input, penanganan error global, endpoint laporan berbasis Stream, dan metode generik pada modul `api`. Saya menambahkan anotasi `@NotNull` dan `@NotBlank` di `AsetRequest`, `@Valid` di `AsetController.buat`, serta pengecekan kode ganda (`AsetSudahAdaException`) di `AsetService.buat`. Saya juga melengkapi `GlobalExceptionHandler` untuk memetakan error validasi (`400` + map `kesalahan` per field), `IllegalArgumentException` (`400`), `AsetTidakDitemukanException` (`404`), dan `AsetSudahAdaException` (`409`) ke `KesalahanApi`, serta mengimplementasikan `LaporanController.asetPerJenis` memakai Java Stream dan metode generik `hitungPerKelompok`.

## Keputusan desain

- `AsetRequest` hanya memvalidasi field umum (`jenis`, `kode`, `nama`) dengan Jakarta Validation agar atribut khusus jenis lain tidak saling memblokir
- Metode generik `hitungPerKelompok` ditaruh di `LaporanController` agar agregasi berbasis stream bersifat *type-safe* dan bisa dipakai ulang untuk entitas lain cukup dengan mengganti lambda `penentuKunci`, tanpa menambah folder atau file baru.

## Kendala

- Memastikan dua jenis error validasi tetap terpisah sesuai kontrak.

## Penggunaan AI

- **Alat yang dipakai:** Antigravity (Gemini 4 Hydrogen)
- **Bagian yang dibantu AI:** Penambahan validasi `AsetRequest`, handler `GlobalExceptionHandler`, `LaporanController.asetPerJenis` beserta metode generik hitungPerKelompok.
- **Prompt utama:** `"bantu saya memahammi tugas minggu 13, metode apa yang bagus untuk hitungperkelompok"`
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** Menolak pembuatan folder `umum/` dan file baru `Halaman.java` tanpa persetujuan, lalu memindahkan penerapan Generics ke metode `hitungPerKelompok` di `LaporanController` agar struktur folder tetap sesuai template.
- **Satu hal yang saya pahami lebih baik sekarang:** Jakarta Validation menangani aturan bentuk input di boundary API, `@RestControllerAdvice` menyeragamkan seluruh respons error ke KesalahanApi

## Hasil pengujian

Pengujian `Minggu12AsetApiTest` dan `Minggu13LanjutanApiTest` (termasuk verifikasi `/v3/api-docs`) menghasilkan **BUILD SUCCESS** (`Tests run: 13, Failures: 0, Errors: 0, Skipped: 0`).

```powershell
mvn -pl core -am install -DskipTests
mvn -pl api spring-boot:run
```

### POST aset
```json
{
  "jenis": "RUANG",
  "kode": "R-101",
  "nama": "Lab OOP",
  "kapasitas": 40
}
```
![hasil test](assets/POST.png)

### GET aset
![](assets/GETaset.png)

### GET aset(kode)
```json
R-101
```
![](assets/GETasetkode.png)

### DELETE
![](assets/DELETE.png)