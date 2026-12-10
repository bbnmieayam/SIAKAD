package dao;

import model.PengumpulanTugas;
import config.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PengumpulanTugasDAO {

    private static final String SELECT_JOIN =
        "SELECT p.id_pengumpulan, p.id_tugas, p.id_kst, p.waktu_kumpul, m.nim, m.nama " +
        "FROM pengumpulan_tugas p " +
        "JOIN kst k ON p.id_kst = k.id_kst " +
        "JOIN mahasiswa m ON k.id_mahasiswa = m.id_mahasiswa ";

    public int insert(PengumpulanTugas p) throws SQLException {
        String sql = "INSERT INTO pengumpulan_tugas (id_tugas, id_kst, waktu_kumpul) VALUES (?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getIdTugas());
            ps.setInt(2, p.getIdKst());
            if (p.getWaktuKumpul() != null) ps.setTimestamp(3, Timestamp.valueOf(p.getWaktuKumpul()));
            else ps.setNull(3, Types.TIMESTAMP);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setIdPengumpulan(rs.getInt(1));
                    return p.getIdPengumpulan();
                }
            }
        }
        return -1;
    }

    public boolean delete(int idPengumpulan) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pengumpulan_tugas WHERE id_pengumpulan = ?")) {
            ps.setInt(1, idPengumpulan);
            return ps.executeUpdate() > 0;
        }
    }

   
    public List<PengumpulanTugas> findByTugas(int idTugas) throws SQLException {
        return query(SELECT_JOIN + "WHERE p.id_tugas = ? ORDER BY p.waktu_kumpul", idTugas);
    }

 
    public List<PengumpulanTugas> findByKst(int idKst) throws SQLException {
        return query(SELECT_JOIN + "WHERE p.id_kst = ? ORDER BY p.waktu_kumpul", idKst);
    }
 
    public boolean exists(int idTugas, int idKst) throws SQLException {
        String sql = "SELECT 1 FROM pengumpulan_tugas WHERE id_tugas = ? AND id_kst = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idTugas);
            ps.setInt(2, idKst);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private List<PengumpulanTugas> query(String sql, int param) throws SQLException {
        List<PengumpulanTugas> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PengumpulanTugas p = new PengumpulanTugas();
                    p.setIdPengumpulan(rs.getInt("id_pengumpulan"));
                    p.setIdTugas(rs.getInt("id_tugas"));
                    p.setIdKst(rs.getInt("id_kst"));
                    Timestamp ts = rs.getTimestamp("waktu_kumpul");
                    if (ts != null) p.setWaktuKumpul(ts.toLocalDateTime());
                    p.setNim(rs.getString("nim"));
                    p.setNamaMahasiswa(rs.getString("nama"));
                    list.add(p);
                }
            }
        }
        return list;
    }
}
