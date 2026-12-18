package id.ac.upb.asetpinjam.mahasiswa;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import id.ac.upb.asetpinjam.TestSupport;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/**Delapan unit test buatan mahasiswa untuk pola minggu 10 dan keputusan di docs/asumsi.md. */
@Tag("week10")
class PatternMinggu10Test {

    @Test
    void factoryMembuatSemuaJenisAset() {
        Ruang ruang = (Ruang) AsetFactory.buat(JenisAset.RUANG, "R-101", "Lab Komputer", "40");
        Laptop laptop = (Laptop) AsetFactory.buat(JenisAset.LAPTOP, "L-101", "ThinkPad", "i7/16GB", "INV-101");
        AlatLab alat = (AlatLab) AsetFactory.buat(JenisAset.ALAT_LAB, "T-101", "Mikroskop", "Lab Bio", "SEDANG");

        assertThat(ruang.getKapasitas()).isEqualTo(40);
        assertThat(laptop.getNomorInventaris()).isEqualTo("INV-101");
        assertThat(alat.getTingkatRisiko()).isEqualTo(TingkatRisiko.SEDANG);
    }

    @Test
    void factoryMenolakInputTidakValid() {
        List<ThrowingCallable> kasusSalah = List.of(
                () -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", (String[]) null),
                () -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "0"),
                () -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "20", "ekstra"),
                () -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", " ", "INV-1"),
                () -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab", (String) null),
                () -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab"));

        for (ThrowingCallable aksi : kasusSalah) {
            assertThatThrownBy(aksi).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    void layananDendaMemakaiStrategiYangDisuntikkan() {
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R-2", "Seminar", "60");
        long tarifDasar = Varian.aktif().dendaPerHari;

        assertThat(new LayananDenda(new DendaFlat()).hitung(ruang, 2)).isEqualTo(2 * tarifDasar);
        assertThat(new LayananDenda((a, h) -> Math.min(a.hitungDenda(h), 5_000L)).hitung(ruang, 10))
                .isLessThanOrEqualTo(5_000L);
        assertThatThrownBy(() -> new LayananDenda(new DendaFlat()).hitung(null, 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void dendaProgresifMeningkatSetelahHariKetujuh() {
        Aset laptop = TestSupport.laptop("L-10");
        LayananDenda flat = new LayananDenda(new DendaFlat());
        LayananDenda progresif = new LayananDenda(new DendaProgresif());

        assertThat(progresif.hitung(laptop, 0)).isZero();
        assertThat(progresif.hitung(laptop, 7)).isEqualTo(flat.hitung(laptop, 7));
        assertThat(progresif.hitung(laptop, 10)).isEqualTo(flat.hitung(laptop, 10) + laptop.hitungDenda(3));
    }

    @Test
    void peminjamSamaBolehPinjamDuaKaliDiHariSama() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam ani = TestSupport.peminjam("P-ANI");
        Aset ruang = TestSupport.ruang("R-20");

        jadwal.ajukan(pinjam("S1", ani, ruang, 8, 10));
        jadwal.ajukan(pinjam("S2", ani, ruang, 13, 15));

        assertThat(jadwal.semuaUrutMulai()).extracting(Peminjaman::getId).containsExactly("S1", "S2");
    }

    @Test
    void asetRusakTidakBisaDipinjamDanJadwalDibatalkan() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Aset ruang = TestSupport.ruang("R-30");
        Peminjaman pengajuan = pinjam("PJ-1", TestSupport.peminjam("P1"), ruang, 9, 11);

        jadwal.ajukan(pengajuan);
        pengajuan.ubahStatus(StatusPeminjaman.DISETUJUI);
        ruang.setKondisi(Kondisi.RUSAK_BERAT);
        ruang.setStatus(StatusAset.RUSAK);
        pengajuan.ubahStatus(StatusPeminjaman.DIBATALKAN);

        assertThat(ruang.bisaDipinjam()).isFalse();
        assertThat(jadwal.bentrok(pinjam("PJ-2", TestSupport.peminjam("P2"), ruang, 9, 11))).isFalse();
    }

    @Test
    void diajukanTidakBisaLangsungDibatalkan() {
        Peminjaman pengajuan = pinjam("PJ-3", TestSupport.peminjam("P1"), TestSupport.ruang("R-40"), 10, 12);

        assertThatThrownBy(() -> pengajuan.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class);
        assertThat(pengajuan.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }

    @Test
    void ditolakBebasJadwalDanDiajukanTidakHitungKuota() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam budi = TestSupport.peminjam("P-BUDI");
        Aset laptop1 = TestSupport.laptop("L-1");

        Peminjaman ditolak = pinjam("PJ-TOLAK", budi, laptop1, 9, 11);
        jadwal.ajukan(ditolak);
        ditolak.ubahStatus(StatusPeminjaman.DITOLAK);
        assertThat(jadwal.bentrok(pinjam("PJ-BARU", budi, laptop1, 9, 11))).isFalse();

        for (int i = 1; i <= kuota + 1; i++) {
            int indeks = i;
            assertThatCode(() -> jadwal.ajukan(
                    pinjam("AJ-" + indeks, budi, TestSupport.laptop("L-AJ-" + indeks), 8, 9)))
                    .doesNotThrowAnyException();
        }
    }
}
