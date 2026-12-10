
package dao;

import model.Tugas;
import config.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TugasDAO {

    private static final String SELECT_JOIN =
        "SELECT t.id_tugas, t.id_jadwal, t.judul, t.deskripsi, " +
        "t.tgl_dibuat, t.batas_kumpul, mk.nama_mk " +
        "FROM tugas t " +
        "JOIN jadwal j ON t.id_jadwal = j.id_jadwal " +
        "JOIN mata_kuliah mk ON j.id_mk = mk.id_mk ";

    public int insert(Tugas t) throws SQLException {
        String sql = "INSERT INTO tugas " +
            "(id_jadwal, judul, deskripsi, tgl_dibuat, batas_kumpul) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, t.getIdJadwal());
            ps.setString(2, t.getJudul());
            ps.setString(3, t.getDeskripsi());
            ps.setTimestamp(4, Timestamp.valueOf(t.getTglDibuat()));
            ps.setTimestamp(5, Timestamp.valueOf(t.getBatasKumpul()));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    t.setIdTugas(rs.getInt(1));
                    return t.getIdTugas();
                }
            }
        }

        return -1;
    }

    public boolean update(Tugas t) throws SQLException {
        String sql = "UPDATE tugas SET judul = ?, deskripsi = ?, " +
                     "batas_kumpul = ? WHERE id_tugas = ?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, t.getJudul());
            ps.setString(2, t.getDeskripsi());
            ps.setTimestamp(3, Timestamp.valueOf(t.getBatasKumpul()));
            ps.setInt(4, t.getIdTugas());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idTugas) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "DELETE FROM tugas WHERE id_tugas = ?")) {

            ps.setInt(1, idTugas);
            return ps.executeUpdate() > 0;
        }
    }

    public Tugas findById(int idTugas) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 SELECT_JOIN + "WHERE t.id_tugas = ?")) {

            ps.setInt(1, idTugas);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Tugas> findByJadwal(int idJadwal) throws SQLException {
        return query(
            SELECT_JOIN + "WHERE t.id_jadwal = ? ORDER BY t.batas_kumpul",
            idJadwal
        );
    }

    public List<Tugas> findByMahasiswa(int idMahasiswa) throws SQLException {
        return query(
            SELECT_JOIN +
            "JOIN kst k ON k.id_jadwal = t.id_jadwal " +
            "WHERE k.id_mahasiswa = ? ORDER BY t.batas_kumpul",
            idMahasiswa
        );
    }

    private List<Tugas> query(String sql, int param) throws SQLException {
        List<Tugas> list = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, param);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }

        return list;
    }

    private Tugas map(ResultSet rs) throws SQLException {
        Tugas t = new Tugas();

        t.setIdTugas(rs.getInt("id_tugas"));
        t.setIdJadwal(rs.getInt("id_jadwal"));
        t.setJudul(rs.getString("judul"));
        t.setDeskripsi(rs.getString("deskripsi"));

        Timestamp dibuat = rs.getTimestamp("tgl_dibuat");
        if (dibuat != null) {
            t.setTglDibuat(dibuat.toLocalDateTime());
        }

        Timestamp batas = rs.getTimestamp("batas_kumpul");
        if (batas != null) {
            t.setBatasKumpul(batas.toLocalDateTime());
        }

        t.setNamaMk(rs.getString("nama_mk"));

        return t;
    }
}
