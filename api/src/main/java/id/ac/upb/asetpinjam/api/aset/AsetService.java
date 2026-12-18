package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;

/**
 * Minggu 12-13: logika aplikasi di antara controller dan repository.
 * Gunakan AsetFactory dari modul core untuk membuat objek aset (jangan membuat sendiri per jenis di sini).
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository tidak boleh null");
    }

    /**
     * Membuat aset dari permintaan lewat AsetFactory lalu menyimpannya.
     * Minggu 13: kode yang sudah ada melempar AsetSudahAdaException.
     */
    public AsetResponse buat(AsetRequest permintaan) {
        if (permintaan == null) {
            throw new IllegalArgumentException("Permintaan aset tidak boleh null");
        }
        Aset aset = AsetFactory.buat(
                permintaan.jenis(),
                permintaan.kode(),
                permintaan.nama(),
                ekstrakAtribut(permintaan));
        if (repository.cariByKode(aset.getKode()).isPresent()) {
            throw new AsetSudahAdaException(aset.getKode());
        }
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    /** Mencari aset berdasarkan kode; tidak ketemu melempar AsetTidakDitemukanException. */
    public AsetResponse cari(String kode) {
        return repository.cariByKode(kode)
                .map(AsetResponse::dari)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
    }

    /** Mengembalikan daftar semua aset. */
    public List<AsetResponse> semua() {
        return repository.semua().stream()
                .map(AsetResponse::dari)
                .toList();
    }

    /** Menghapus aset berdasarkan kode; tidak ketemu melempar AsetTidakDitemukanException. */
    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }

    private static String[] ekstrakAtribut(AsetRequest permintaan) {
        if (permintaan.jenis() == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        return switch (permintaan.jenis()) {
            case RUANG -> {
                if (permintaan.kapasitas() == null) {
                    throw new IllegalArgumentException("Kapasitas ruang wajib diisi");
                }
                yield new String[] {String.valueOf(permintaan.kapasitas())};
            }
            case LAPTOP -> new String[] {permintaan.spesifikasi(), permintaan.nomorInventaris()};
            case ALAT_LAB -> new String[] {permintaan.laboratorium(), permintaan.tingkatRisiko()};
        };
    }
}
