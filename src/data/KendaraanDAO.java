package data;

import config.KoneksiDB;
import model.Kendaraan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KendaraanDAO {

    public void tambah(Kendaraan k) throws SQLException {
        String sql = "INSERT INTO kendaraan (plat_nomor, merk, jenis, tarif_per_hari) VALUES (?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, k.getPlatNomor());
                ps.setString(2, k.getMerk());
                ps.setString(3, k.getJenis());
                ps.setDouble(4, k.getTarifPerHari());
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void ubah(Kendaraan k) throws SQLException {
        String sql = "UPDATE kendaraan SET plat_nomor=?, merk=?, jenis=?, tarif_per_hari=? WHERE id=?";
        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, k.getPlatNomor());
                ps.setString(2, k.getMerk());
                ps.setString(3, k.getJenis());
                ps.setDouble(4, k.getTarifPerHari());
                ps.setInt(5, k.getId());
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM kendaraan WHERE id=?";
        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Kendaraan> cari(String kataKunci) throws SQLException {
        List<Kendaraan> hasil = new ArrayList<>();
        boolean semua = (kataKunci == null || kataKunci.trim().isEmpty());
        String sql = semua
                ? "SELECT * FROM kendaraan ORDER BY id"
                : "SELECT * FROM kendaraan WHERE plat_nomor LIKE ? OR merk LIKE ? ORDER BY id";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!semua) {
                String pola = "%" + kataKunci.trim() + "%";
                ps.setString(1, pola);
                ps.setString(2, pola);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Kendaraan(
                            rs.getInt("id"),
                            rs.getString("plat_nomor"),
                            rs.getString("merk"),
                            rs.getString("jenis"),
                            rs.getDouble("tarif_per_hari")));
                }
            }
        }
        return hasil;
    }
}
