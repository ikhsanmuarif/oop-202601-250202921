package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import id.ac.upb.asetpinjam.TestSupport;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;

/**
 * Keputusan batas bentrok: rentang [mulai, selesai). Peminjaman yang selesai tepat saat peminjaman lain
 * mulai pada aset yang sama TIDAK bentrok. Alasan ada di docs/asumsi.md.
 */
@Tag("minggu7")
class BatasBentrokTest {

    @Test
    void selesaiSamaDenganMulaiTidakBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        var aset = TestSupport.ruang("R-1");
        jadwal.tambah(pinjam("1", TestSupport.peminjam("P1"), aset, 13, 15));

        var berikutnya = pinjam("2", TestSupport.peminjam("P2"), aset, 15, 17);

        assertThat(jadwal.bentrok(berikutnya)).isFalse();
    }
}