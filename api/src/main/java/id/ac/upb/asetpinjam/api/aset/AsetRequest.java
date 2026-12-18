package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.JenisAset;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Badan permintaan untuk membuat aset. Atribut yang dipakai bergantung pada jenis:
 * RUANG: kapasitas; LAPTOP: spesifikasi, nomorInventaris; ALAT_LAB: laboratorium, tingkatRisiko.
 *
 * <p>Minggu 13: validasi dasar memakai @NotNull dan @NotBlank; atribut opsional per jenis
 * divalidasi oleh AsetFactory agar tidak memblokir jenis aset lainnya.
 */
public record AsetRequest(
        @NotNull(message = "Jenis aset wajib diisi") JenisAset jenis,
        @NotBlank(message = "Kode aset wajib diisi") String kode,
        @NotBlank(message = "Nama aset wajib diisi") String nama,
        Integer kapasitas,
        String spesifikasi,
        String nomorInventaris,
        String laboratorium,
        String tingkatRisiko) {
}
