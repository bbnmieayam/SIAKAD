
package dao;

import model.Kst;
import config.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KstDAO {

    private static final String SELECT_JOIN =
        "SELECT k.id_kst, k.id_mahasiswa, k.id_jadwal, k.tgl_ambil, " +
        "mk.kode_mk, mk.nama_mk, mk.sks, j.kelas " +
        "FROM kst k " +
        "JOIN jadwal j ON k.id_jadwal = j.id_jadwal " +
        "JOIN mata_kuliah mk ON j.id_mk = mk.id_mk ";

    public int insert(Kst kst) throws SQLException {
        String sql = "INSERT INTO kst (id_mahasiswa, id_jadwal, tgl_ambil) VALUES (?, ?, ?)";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, kst.getIdMahasiswa());
            ps.setInt(2, kst.getIdJadwal());
            ps.setTimestamp(3, Timestamp.valueOf(kst.getTglAmbil()));
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    kst.setIdKst(rs.getInt(1));
                    return kst.getIdKst();
                }
            }
        }
        return -1;
    }

    public boolean delete(int idKst) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "DELETE FROM kst WHERE id_kst = ?")) {

            ps.setInt(1, idKst);
            return ps.executeUpdate() > 0;
        }
    }

    public Kst findById(int idKst) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 SELECT_JOIN + "WHERE k.id_kst = ?")) {

            ps.setInt(1, idKst);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Kst> findByMahasiswa(int idMahasiswa) throws SQLException {
        return query(
            SELECT_JOIN + "WHERE k.id_mahasiswa = ? ORDER BY mk.nama_mk",
            idMahasiswa
        );
    }

    public List<Kst> findByMahasiswaAndPeriode(int idMahasiswa, int idPeriode) throws SQLException {
        return query(
            SELECT_JOIN + "WHERE k.id_mahasiswa = ? AND j.id_periode = ? ORDER BY mk.nama_mk",
            idMahasiswa, idPeriode
        );
    }

    public List<Kst> findByJadwal(int idJadwal) throws SQLException {
        return query(
            SELECT_JOIN + "WHERE k.id_jadwal = ?",
            idJadwal
        );
    }

    public boolean exists(int idMahasiswa, int idJadwal) throws SQLException {
        String sql = "SELECT 1 FROM kst WHERE id_mahasiswa = ? AND id_jadwal = ?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idMahasiswa);
            ps.setInt(2, idJadwal);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int countByJadwal(int idJadwal) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kst WHERE id_jadwal = ?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idJadwal);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int totalSks(int idMahasiswa, int idPeriode) throws SQLException {
        String sql =
            "SELECT COALESCE(SUM(mk.sks), 0) " +
            "FROM kst k " +
            "JOIN jadwal j ON k.id_jadwal = j.id_jadwal " +
            "JOIN mata_kuliah mk ON j.id_mk = mk.id_mk " +
            "WHERE k.id_mahasiswa = ? AND j.id_periode = ?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idMahasiswa);
            ps.setInt(2, idPeriode);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private List<Kst> query(String sql, int... params) throws SQLException {
        List<Kst> list = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setInt(i + 1, params[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }

        return list;
    }

    private Kst map(ResultSet rs) throws SQLException {
        Kst k = new Kst();

        k.setIdKst(rs.getInt("id_kst"));
        k.setIdMahasiswa(rs.getInt("id_mahasiswa"));
        k.setIdJadwal(rs.getInt("id_jadwal"));

        Timestamp ts = rs.getTimestamp("tgl_ambil");
        if (ts != null) {
            k.setTglAmbil(ts.toLocalDateTime());
        }

        k.setKodeMk(rs.getString("kode_mk"));
        k.setNamaMk(rs.getString("nama_mk"));
        k.setSks(rs.getInt("sks"));
        k.setKelas(rs.getString("kelas"));

        return k;
    }
}
