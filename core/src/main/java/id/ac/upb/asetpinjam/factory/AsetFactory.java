package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * Buat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     * Jumlah atribut salah, angka tidak valid, atau jenis null: IllegalArgumentException.
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null || atribut == null) {
            throw new IllegalArgumentException("Jenis dan atribut tidak boleh null");
        }
        int jumlah = jenis == JenisAset.RUANG ? 1 : 2;
        if (atribut.length != jumlah) {
            throw new IllegalArgumentException("Jenis " + jenis + " membutuhkan " + jumlah + " atribut");
        }
        for (String nilai : atribut) {
            if (nilai == null || nilai.isBlank()) {
                throw new IllegalArgumentException("Atribut tidak boleh null atau kosong");
            }
        }
        return switch (jenis) {
            case RUANG -> new Ruang(kode, nama, Integer.parseInt(atribut[0].trim()));
            case LAPTOP -> new Laptop(kode, nama, atribut[0], atribut[1]);
            case ALAT_LAB -> new AlatLab(kode, nama, atribut[0], TingkatRisiko.valueOf(atribut[1].trim()));
        };
    }
}
