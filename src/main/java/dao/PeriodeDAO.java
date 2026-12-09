package dao;

import config.DatabaseConnection;
import model.Periode;
import java.sql.Connection;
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
}