package id.ac.upb.asetpinjam.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;

/**
 * Minggu 11: implementasi JDBC. WAJIB PreparedStatement (tidak boleh menggabung string SQL dengan input),
 * try-with-resources, dan SQLException dibungkus DataAksesException.
 * Pembuatan objek dari baris database gunakan AsetFactory (minggu 10).
 */
public class JdbcAsetDAO implements AsetDAO {

    private static final String KOLOM_ASET =
            "kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko";

    private static final String SQL_SIMPAN =
            "INSERT INTO aset (" + KOLOM_ASET + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_CARI_KODE =
            "SELECT " + KOLOM_ASET + " FROM aset WHERE kode = ?";

    private static final String SQL_SEMUA =
            "SELECT " + KOLOM_ASET + " FROM aset ORDER BY kode";

    private static final String SQL_PERBARUI =
            "UPDATE aset SET nama = ?, jenis = ?, status = ?, kondisi = ?, "
                    + "kapasitas = ?, spesifikasi = ?, nomor_inventaris = ?, laboratorium = ?, tingkat_risiko = ? "
                    + "WHERE kode = ?";

    private static final String SQL_HAPUS =
            "DELETE FROM aset WHERE kode = ?";

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        this.sumberKoneksi = Objects.requireNonNull(sumberKoneksi, "sumberKoneksi tidak boleh null");
    }

    @Override
    public void simpan(Aset aset) {
        if (aset == null) {
            throw new IllegalArgumentException("Aset tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_SIMPAN)) {
            ps.setString(1, aset.getKode());
            isiAtributAset(ps, aset, 2);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan aset dengan kode " + aset.getKode(), e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        if (kode == null) {
            return Optional.empty();
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_CARI_KODE)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(petakanAset(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset dengan kode " + kode, e);
        }
    }

    @Override
    public List<Aset> semua() {
        List<Aset> hasil = new ArrayList<>();
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_SEMUA);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(petakanAset(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil daftar aset", e);
        }
    }

    @Override
    public void perbarui(Aset aset) {
        if (aset == null) {
            throw new IllegalArgumentException("Aset tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_PERBARUI)) {
            isiAtributAset(ps, aset, 1);
            ps.setString(10, aset.getKode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset dengan kode " + aset.getKode(), e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        if (kode == null) {
            return false;
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_HAPUS)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset dengan kode " + kode, e);
        }
    }

    private static void isiAtributAset(PreparedStatement ps, Aset aset, int indeksAwal) throws SQLException {
        ps.setString(indeksAwal, aset.getNama());
        ps.setString(indeksAwal + 1, aset.getJenis().name());
        ps.setString(indeksAwal + 2, aset.getStatus().name());
        ps.setString(indeksAwal + 3, aset.getKondisi().name());

        if (aset instanceof Ruang ruang) {
            ps.setInt(indeksAwal + 4, ruang.getKapasitas());
        } else {
            ps.setNull(indeksAwal + 4, Types.INTEGER);
        }

        if (aset instanceof Laptop laptop) {
            ps.setString(indeksAwal + 5, laptop.getSpesifikasi());
            ps.setString(indeksAwal + 6, laptop.getNomorInventaris());
        } else {
            ps.setNull(indeksAwal + 5, Types.VARCHAR);
            ps.setNull(indeksAwal + 6, Types.VARCHAR);
        }

        if (aset instanceof AlatLab alat) {
            ps.setString(indeksAwal + 7, alat.getLaboratorium());
            ps.setString(indeksAwal + 8, alat.getTingkatRisiko().name());
        } else {
            ps.setNull(indeksAwal + 7, Types.VARCHAR);
            ps.setNull(indeksAwal + 8, Types.VARCHAR);
        }
    }

    private static Aset petakanAset(ResultSet rs) throws SQLException {
        JenisAset jenis = JenisAset.valueOf(rs.getString("jenis"));
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        String[] atribut = switch (jenis) {
            case RUANG -> new String[] {String.valueOf(rs.getInt("kapasitas"))};
            case LAPTOP -> new String[] {rs.getString("spesifikasi"), rs.getString("nomor_inventaris")};
            case ALAT_LAB -> new String[] {rs.getString("laboratorium"), rs.getString("tingkat_risiko")};
        };

        Aset aset = AsetFactory.buat(jenis, kode, nama, atribut);
        aset.setStatus(StatusAset.valueOf(rs.getString("status")));
        aset.setKondisi(Kondisi.valueOf(rs.getString("kondisi")));
        return aset;
    }
}
