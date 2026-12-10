package dao;

import config.DatabaseConnection;
import model.Periode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PeriodeDAO {

    public List<Periode> findAll() throws SQLException {
        String sql =
            "SELECT id_periode, tahun_ajaran, semester, "
            + "tgl_mulai, tgl_selesai, aktif "
            + "FROM periode "
            + "ORDER BY tahun_ajaran DESC, "
            + "FIELD(semester, 'GANJIL', 'GENAP', 'ANTARA')";

        List<Periode> daftar = new ArrayList<>();

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery()
        ) {
            while (resultSet.next()) {
                Periode periode = new Periode(
                    resultSet.getInt("id_periode"),
                    resultSet.getString("tahun_ajaran"),
                    resultSet.getString("semester"),
                    resultSet.getDate("tgl_mulai").toLocalDate(),
                    resultSet.getDate("tgl_selesai").toLocalDate(),
                    resultSet.getBoolean("aktif")
                );

                daftar.add(periode);
            }
        }

        return daftar;
    }

    public int insert(Periode periode) throws SQLException {
        String sql =
            "INSERT INTO periode "
            + "(tahun_ajaran, semester, tgl_mulai, tgl_selesai, aktif) "
            + "VALUES (?, ?, ?, ?, ?)";

        return simpan(periode, sql, false);
    }

    public int update(Periode periode) throws SQLException {
        String sql =
            "UPDATE periode "
            + "SET tahun_ajaran = ?, semester = ?, tgl_mulai = ?, "
            + "tgl_selesai = ?, aktif = ? "
            + "WHERE id_periode = ?";

        return simpan(periode, sql, true);
    }

    public int delete(int idPeriode) throws SQLException {
        String sql = "DELETE FROM periode WHERE id_periode = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, idPeriode);

            return preparedStatement.executeUpdate();
        }
    }

    private int simpan(Periode periode, String sql, boolean untukUpdate)
            throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                if (periode.isAktif()) {
                    nonaktifkanLain(
                        connection,
                        untukUpdate ? periode.getIdPeriode() : 0
                    );
                }

                int rows;

                try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
                    preparedStatement.setString(1, periode.getTahunAjaran());
                    preparedStatement.setString(2, periode.getSemester());
                    preparedStatement.setDate(3, Date.valueOf(periode.getTglMulai()));
                    preparedStatement.setDate(4, Date.valueOf(periode.getTglSelesai()));
                    preparedStatement.setBoolean(5, periode.isAktif());

                    if (untukUpdate) {
                        preparedStatement.setInt(6, periode.getIdPeriode());
                    }

                    rows = preparedStatement.executeUpdate();
                }

                if (rows == 0) {
                    // Data tidak ditemukan: batalkan, jangan sampai periode lain ikut nonaktif.
                    connection.rollback();
                    return 0;
                }

                connection.commit();
                return rows;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private void nonaktifkanLain(Connection connection, int idPeriodeDikecualikan)
            throws SQLException {
        String sql = "UPDATE periode SET aktif = 0 WHERE id_periode <> ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, idPeriodeDikecualikan);
            preparedStatement.executeUpdate();
        }
    }
}