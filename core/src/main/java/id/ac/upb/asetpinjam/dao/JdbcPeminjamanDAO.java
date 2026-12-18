package id.ac.upb.asetpinjam.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;

/**
 * Minggu 11. Aturan sama dengan JdbcAsetDAO. Aset dimuat lewat AsetDAO yang diberikan,
 * peminjam dari tabel peminjam (join atau query terpisah, keputusan Anda).
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private static final String SQL_SIMPAN =
            "INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status) VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_CARI_ID =
            "SELECT pj.id, pj.peminjam_id, pm.nama AS peminjam_nama, pj.aset_kode, pj.mulai, pj.selesai, pj.status "
                    + "FROM peminjaman pj "
                    + "JOIN peminjam pm ON pm.id = pj.peminjam_id "
                    + "WHERE pj.id = ?";

    private static final String SQL_PERBARUI_STATUS =
            "UPDATE peminjaman SET status = ? WHERE id = ?";

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = Objects.requireNonNull(sumberKoneksi, "sumberKoneksi tidak boleh null");
        this.asetDao = Objects.requireNonNull(asetDao, "asetDao tidak boleh null");
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        if (peminjaman == null) {
            throw new IllegalArgumentException("Peminjaman tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_SIMPAN)) {
            ps.setString(1, peminjaman.getId());
            ps.setString(2, peminjaman.getPeminjam().id());
            ps.setString(3, peminjaman.getAset().getKode());
            ps.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
            ps.setString(6, peminjaman.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman dengan id " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        BarisPeminjaman baris = muatBaris(id);
        if (baris == null) {
            return Optional.empty();
        }
        Aset aset = asetDao.cariByKode(baris.asetKode())
                .orElseThrow(() -> new DataAksesException(
                        "Aset dengan kode " + baris.asetKode() + " tidak ditemukan untuk peminjaman " + id,
                        null));
        Peminjaman peminjaman = new Peminjaman(
                baris.id(),
                baris.peminjam(),
                aset,
                baris.mulai(),
                baris.selesai());
        peminjaman.setStatusDariPenyimpanan(baris.status());
        return Optional.of(peminjaman);
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        if (status == null) {
            throw new IllegalArgumentException("Status peminjaman tidak boleh null");
        }
        if (id == null) {
            return false;
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_PERBARUI_STATUS)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman dengan id " + id, e);
        }
    }

    private BarisPeminjaman muatBaris(String id) {
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_CARI_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new BarisPeminjaman(
                        rs.getString("id"),
                        new Peminjam(rs.getString("peminjam_id"), rs.getString("peminjam_nama")),
                        rs.getString("aset_kode"),
                        rs.getTimestamp("mulai").toLocalDateTime(),
                        rs.getTimestamp("selesai").toLocalDateTime(),
                        StatusPeminjaman.valueOf(rs.getString("status")));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman dengan id " + id, e);
        }
    }

    private record BarisPeminjaman(
            String id,
            Peminjam peminjam,
            String asetKode,
            LocalDateTime mulai,
            LocalDateTime selesai,
            StatusPeminjaman status) {
    }
}
