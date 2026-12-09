package dao;

import config.DatabaseConnection;
import model.Jadwal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class JadwalDAO {

    public List<Jadwal> findAll() throws SQLException {
        String sql =
            "SELECT j.id_jadwal, j.id_mk, j.id_dosen, j.id_periode, "
            + "j.id_ruangan, j.kelas, j.hari, j.jam_mulai, j.jam_selesai, "
            + "j.kuota, m.kode_mk, m.nama_mk, d.nama AS nama_dosen, "
            + "p.tahun_ajaran, p.semester, r.kode_ruangan "
            + "FROM jadwal j "
            + "JOIN mata_kuliah m ON j.id_mk = m.id_mk "
            + "JOIN dosen d ON j.id_dosen = d.id_dosen "
            + "JOIN periode p ON j.id_periode = p.id_periode "
            + "JOIN ruangan r ON j.id_ruangan = r.id_ruangan "
            + "ORDER BY p.tahun_ajaran DESC, "
            + "FIELD(p.semester, 'GANJIL', 'GENAP', 'ANTARA'), "
            + "FIELD(j.hari, 'SENIN', 'SELASA', 'RABU', 'KAMIS', 'JUMAT', 'SABTU'), "
            + "j.jam_mulai";

        List<Jadwal> daftar = new ArrayList<>();

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery()
        ) {
            while (resultSet.next()) {
                Jadwal jadwal = new Jadwal(
                    resultSet.getInt("id_jadwal"),
                    resultSet.getInt("id_mk"),
                    resultSet.getInt("id_dosen"),
                    resultSet.getInt("id_periode"),
                    resultSet.getInt("id_ruangan"),
                    resultSet.getString("kelas"),
                    resultSet.getString("hari"),
                    resultSet.getTime("jam_mulai").toLocalTime(),
                    resultSet.getTime("jam_selesai").toLocalTime(),
                    resultSet.getInt("kuota")
                );
                jadwal.setKodeMk(resultSet.getString("kode_mk"));
                jadwal.setNamaMk(resultSet.getString("nama_mk"));
                jadwal.setNamaDosen(resultSet.getString("nama_dosen"));
                jadwal.setPeriode(
                    resultSet.getString("tahun_ajaran") + " "
                    + resultSet.getString("semester")
                );
                jadwal.setKodeRuangan(resultSet.getString("kode_ruangan"));

                daftar.add(jadwal);
            }
        }

        return daftar;
    }

    // Daftar dosen untuk ComboBox (tabel dosen hanya dibaca)
    public List<Jadwal.Pilihan> findDosen() throws SQLException {
        String sql = "SELECT id_dosen, nama FROM dosen ORDER BY nama";

        List<Jadwal.Pilihan> daftar = new ArrayList<>();

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery()
        ) {
            while (resultSet.next()) {
                daftar.add(new Jadwal.Pilihan(
                    resultSet.getInt("id_dosen"),
                    resultSet.getString("nama")
                ));
            }
        }

        return daftar;
    }

    // Mengembalikan pesan bentrok, atau null jika jadwal aman.
    // idJadwalAbaikan = id jadwal yang sedang diubah (0 jika jadwal baru).
    public String cariBentrok(
            int idPeriode,
            int idRuangan,
            int idDosen,
            String hari,
            LocalTime jamMulai,
            LocalTime jamSelesai,
            int idJadwalAbaikan) throws SQLException {
        String sql =
            "SELECT id_ruangan, id_dosen FROM jadwal "
            + "WHERE id_periode = ? AND hari = ? AND id_jadwal <> ? "
            + "AND jam_mulai < ? AND jam_selesai > ? "
            + "AND (id_ruangan = ? OR id_dosen = ?)";

        boolean ruanganBentrok = false;
        boolean dosenBentrok = false;

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, idPeriode);
            preparedStatement.setString(2, hari);
            preparedStatement.setInt(3, idJadwalAbaikan);
            preparedStatement.setTime(4, Time.valueOf(jamSelesai));
            preparedStatement.setTime(5, Time.valueOf(jamMulai));
            preparedStatement.setInt(6, idRuangan);
            preparedStatement.setInt(7, idDosen);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    ruanganBentrok |= resultSet.getInt("id_ruangan") == idRuangan;
                    dosenBentrok |= resultSet.getInt("id_dosen") == idDosen;
                }
            }
        }

        if (ruanganBentrok && dosenBentrok) {
            return "Ruangan dan dosen sudah terpakai pada hari dan jam tersebut.";
        } else if (ruanganBentrok) {
            return "Ruangan sudah terpakai pada hari dan jam tersebut.";
        } else if (dosenBentrok) {
            return "Dosen sudah mengajar pada hari dan jam tersebut.";
        }

        return null;
    }

    public int insert(Jadwal jadwal) throws SQLException {
        String sql =
            "INSERT INTO jadwal "
            + "(id_mk, id_dosen, id_periode, id_ruangan, kelas, hari, "
            + "jam_mulai, jam_selesai, kuota) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            isiParameter(preparedStatement, jadwal);

            return preparedStatement.executeUpdate();
        }
    }

    public int update(Jadwal jadwal) throws SQLException {
        String sql =
            "UPDATE jadwal "
            + "SET id_mk = ?, id_dosen = ?, id_periode = ?, id_ruangan = ?, "
            + "kelas = ?, hari = ?, jam_mulai = ?, jam_selesai = ?, kuota = ? "
            + "WHERE id_jadwal = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            isiParameter(preparedStatement, jadwal);
            preparedStatement.setInt(10, jadwal.getIdJadwal());

            return preparedStatement.executeUpdate();
        }
    }

    public int delete(int idJadwal) throws SQLException {
        String sql = "DELETE FROM jadwal WHERE id_jadwal = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, idJadwal);

            return preparedStatement.executeUpdate();
        }
    }

    private void isiParameter(PreparedStatement preparedStatement, Jadwal jadwal)
            throws SQLException {
        preparedStatement.setInt(1, jadwal.getIdMk());
        preparedStatement.setInt(2, jadwal.getIdDosen());
        preparedStatement.setInt(3, jadwal.getIdPeriode());
        preparedStatement.setInt(4, jadwal.getIdRuangan());
        preparedStatement.setString(5, jadwal.getKelas());
        preparedStatement.setString(6, jadwal.getHari());
        preparedStatement.setTime(7, Time.valueOf(jadwal.getJamMulai()));
        preparedStatement.setTime(8, Time.valueOf(jadwal.getJamSelesai()));
        preparedStatement.setInt(9, jadwal.getKuota());
    }
}