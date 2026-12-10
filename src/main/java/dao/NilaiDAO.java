package dao;

import config.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Nilai;

public class NilaiDAO {

    // Query dasar: semua KST (baris KRS) ditampilkan, walau nilainya belum diisi (LEFT JOIN)
    private static final String SELECT_NILAI =
            "SELECT COALESCE(n.id_nilai, 0) AS id_nilai, k.id_kst, "
            + "n.nilai_tugas, n.nilai_uts, n.nilai_uas, "
            + "m.nim, m.nama, mk.nama_mk, mk.sks "
            + "FROM kst k "
            + "JOIN mahasiswa m ON k.id_mahasiswa = m.id_mahasiswa "
            + "JOIN jadwal j ON k.id_jadwal = j.id_jadwal "
            + "JOIN mata_kuliah mk ON j.id_mk = mk.id_mk "
            + "LEFT JOIN nilai n ON n.id_kst = k.id_kst ";

    // untuk layar dosen: semua mahasiswa dalam satu jadwal kelas
    public List<Nilai> getByJadwal(int idJadwal) throws SQLException {
        String sql = SELECT_NILAI + "WHERE k.id_jadwal = ? ORDER BY m.nim";
        List<Nilai> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idJadwal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    // untuk layar mahasiswa: semua mata kuliah milik satu mahasiswa
    public List<Nilai> getByMahasiswa(int idMahasiswa) throws SQLException {
        String sql = SELECT_NILAI + "WHERE k.id_mahasiswa = ? ORDER BY mk.nama_mk";
        List<Nilai> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMahasiswa);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    // simpan nilai: kalau KST ini belum punya nilai maka ditambah, kalau sudah maka diubah
    // (butuh kolom id_kst di tabel nilai bertipe UNIQUE)
    public void simpan(Nilai nilai) throws SQLException {
        String sql = "INSERT INTO nilai (id_kst, nilai_tugas, nilai_uts, nilai_uas) "
                   + "VALUES (?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE nilai_tugas = VALUES(nilai_tugas), "
                   + "nilai_uts = VALUES(nilai_uts), nilai_uas = VALUES(nilai_uas)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nilai.getIdKst());
            isiAngka(ps, 2, nilai.getNilaiTugas());
            isiAngka(ps, 3, nilai.getNilaiUts());
            isiAngka(ps, 4, nilai.getNilaiUas());
            ps.executeUpdate();
        }
    }

    public void delete(int idKst) throws SQLException {
        String sql = "DELETE FROM nilai WHERE id_kst = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKst);
            ps.executeUpdate();
        }
    }

    // kolom kosong disimpan sebagai NULL (bukan 0)
    private void isiAngka(PreparedStatement ps, int urutan, BigDecimal angka) throws SQLException {
        if (angka == null) {
            ps.setNull(urutan, Types.DECIMAL);
        } else {
            ps.setBigDecimal(urutan, angka);
        }
    }

    private Nilai map(ResultSet rs) throws SQLException {
        Nilai nilai = new Nilai();
        nilai.setIdNilai(rs.getInt("id_nilai"));
        nilai.setIdKst(rs.getInt("id_kst"));
        nilai.setNilaiTugas(rs.getBigDecimal("nilai_tugas"));
        nilai.setNilaiUts(rs.getBigDecimal("nilai_uts"));
        nilai.setNilaiUas(rs.getBigDecimal("nilai_uas"));
        nilai.setNim(rs.getString("nim"));
        nilai.setNamaMahasiswa(rs.getString("nama"));
        nilai.setNamaMk(rs.getString("nama_mk"));
        nilai.setSks(rs.getInt("sks"));
        return nilai;
    }
}