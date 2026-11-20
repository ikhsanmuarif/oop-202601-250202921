package id.ac.upb.asetpinjam.jadwal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import id.ac.upb.asetpinjam.model.Peminjaman;


public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * True jika {@code baru} bentrok dengan peminjaman yang sudah ada untuk ASET YANG SAMA
     * (aset dianggap sama bila kodenya sama).
     *
     * <p>Rentang waktu diperlakukan setengah terbuka [mulai, selesai): dua rentang bentrok bila
     * {@code baru.mulai < lama.selesai} dan {@code lama.mulai < baru.selesai}. Jadi peminjaman yang
     * selesai tepat saat peminjaman lain mulai TIDAK bentrok (keputusan dicatat di docs/asumsi.md).
     */
    public boolean bentrok(Peminjaman baru) {
        if (baru == null) {
            throw new IllegalArgumentException("peminjaman tidak boleh null");
        }
        String kode = baru.getAset().getKode();
        for (Peminjaman lama : daftar) {
            boolean asetSama = lama.getAset().getKode().equals(kode);
            boolean tumpangTindih = baru.getMulai().isBefore(lama.getSelesai())
                    && lama.getMulai().isBefore(baru.getSelesai());
            if (asetSama && tumpangTindih) {
                return true;
            }
        }
        return false;
    }

    /** Semua peminjaman, diurutkan menurut waktu mulai (menaik). Mengembalikan salinan. */
    public List<Peminjaman> semuaUrutMulai() {
        List<Peminjaman> hasil = new ArrayList<>(daftar);
        hasil.sort(Comparator.comparing(Peminjaman::getMulai));
        return hasil;
    }

    /** Peminjaman dikelompokkan menurut kode aset; urutan dalam kelompok mengikuti urutan penambahan. */
    public Map<String, List<Peminjaman>> perAset() {
        Map<String, List<Peminjaman>> peta = new LinkedHashMap<>();
        for (Peminjaman p : daftar) {
            peta.computeIfAbsent(p.getAset().getKode(), k -> new ArrayList<>()).add(p);
        }
        return peta;
    }

    /** Hapus peminjaman berdasarkan id. True jika ada yang terhapus. */
    public boolean hapus(String id) {
        if (id == null) {
            return false;
        }
        return daftar.removeIf(p -> p.getId().equals(id));
    }

    /**
     * TODO minggu 9: periksa lalu tambahkan.
     * Bentrok: PeminjamanBentrokException. Peminjam sudah memegang {@link #kuotaLaptop()} laptop yang
     * aktif (status DISETUJUI atau DIPINJAM) dan mengajukan laptop lagi: KuotaHabisException.
     */
    public void ajukan(Peminjaman baru) {
        throw new UnsupportedOperationException("TODO minggu 9: ajukan");
    }
}