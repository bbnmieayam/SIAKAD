
package dao;

import model.Nilai;
import config.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NilaiDAO {

    public boolean save(Nilai n) throws SQLException {
        String sql = "INSERT INTO nilai (id_kst, nilai_tugas, nilai_uts, nilai_uas) VALUES (?,?,?,?) " +
                     "ON DUPLICATE KEY UPDATE nilai_tugas = VALUES(nilai_tugas), " +
                     "nilai_uts = VALUES(nilai_uts), nilai_uas = VALUES(nilai_uas)";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, n.getIdKst());
            setDecimal(ps, 2, n.getNilaiTugas());
            setDecimal(ps, 3, n.getNilaiUts());
            setDecimal(ps, 4, n.getNilaiUas());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idKst) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "DELETE FROM nilai WHERE id_kst = ?")) {

            ps.setInt(1, idKst);
            return ps.executeUpdate() > 0;
        }
    }

    public Nilai findByKst(int idKst) throws SQLException {
        String sql = "SELECT id_nilai, id_kst, nilai_tugas, nilai_uts, nilai_uas " +
                     "FROM nilai WHERE id_kst = ?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idKst);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                Nilai n = new Nilai();
                n.setIdNilai(rs.getInt("id_nilai"));
                n.setIdKst(rs.getInt("id_kst"));
                n.setNilaiTugas(rs.getBigDecimal("nilai_tugas"));
                n.setNilaiUts(rs.getBigDecimal("nilai_uts"));
                n.setNilaiUas(rs.getBigDecimal("nilai_uas"));

                return n;
            }
        }
    }

    public List<Nilai> findByJadwal(int idJadwal) throws SQLException {
        String sql = "SELECT COALESCE(n.id_nilai, 0) AS id_nilai, k.id_kst, " +
                     "n.nilai_tugas, n.nilai_uts, n.nilai_uas, m.nim, m.nama, mk.nama_mk " +
                     "FROM kst k " +
                     "JOIN mahasiswa m ON k.id_mahasiswa = m.id_mahasiswa " +
                     "JOIN jadwal j ON k.id_jadwal = j.id_jadwal " +
                     "JOIN mata_kuliah mk ON j.id_mk = mk.id_mk " +
                     "LEFT JOIN nilai n ON n.id_kst = k.id_kst " +
                     "WHERE k.id_jadwal = ? ORDER BY m.nim";

        return query(sql, idJadwal);
    }

    public List<Nilai> findByMahasiswa(int idMahasiswa) throws SQLException {
        String sql = "SELECT COALESCE(n.id_nilai, 0) AS id_nilai, k.id_kst, " +
                     "n.nilai_tugas, n.nilai_uts, n.nilai_uas, m.nim, m.nama, mk.nama_mk " +
                     "FROM kst k " +
                     "JOIN mahasiswa m ON k.id_mahasiswa = m.id_mahasiswa " +
                     "JOIN jadwal j ON k.id_jadwal = j.id_jadwal " +
                     "JOIN mata_kuliah mk ON j.id_mk = mk.id_mk " +
                     "LEFT JOIN nilai n ON n.id_kst = k.id_kst " +
                     "WHERE k.id_mahasiswa = ? ORDER BY mk.nama_mk";

        return query(sql, idMahasiswa);
    }

    private List<Nilai> query(String sql, int param) throws SQLException {
        List<Nilai> list = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, param);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Nilai n = new Nilai();

                    n.setIdNilai(rs.getInt("id_nilai"));
                    n.setIdKst(rs.getInt("id_kst"));
                    n.setNilaiTugas(rs.getBigDecimal("nilai_tugas"));
                    n.setNilaiUts(rs.getBigDecimal("nilai_uts"));
                    n.setNilaiUas(rs.getBigDecimal("nilai_uas"));
                    n.setNim(rs.getString("nim"));
                    n.setNamaMahasiswa(rs.getString("nama"));
                    n.setNamaMk(rs.getString("nama_mk"));

                    list.add(n);
                }
            }
        }

        return list;
    }

    private void setDecimal(PreparedStatement ps, int idx, BigDecimal v)
            throws SQLException {

        if (v == null) {
            ps.setNull(idx, Types.DECIMAL);
        } else {
            ps.setBigDecimal(idx, v);
        }
    }
}
