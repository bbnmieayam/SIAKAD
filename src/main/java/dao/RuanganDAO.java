package dao;

import config.DatabaseConnection;
import model.Ruangan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RuanganDAO {

    public List<Ruangan> findAll() throws SQLException {
        String sql =
            "SELECT id_ruangan, kode_ruangan, gedung, kapasitas "
            + "FROM ruangan "
            + "ORDER BY gedung, kode_ruangan";

        List<Ruangan> daftar = new ArrayList<>();

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery()
        ) {
            while (resultSet.next()) {
                Ruangan ruangan = new Ruangan(
                    resultSet.getInt("id_ruangan"),
                    resultSet.getString("kode_ruangan"),
                    resultSet.getString("gedung"),
                    resultSet.getInt("kapasitas")
                );

                daftar.add(ruangan);
            }
        }

        return daftar;
    }
    
    public void insert(Ruangan ruangan) throws SQLException {
        String sql = "INSERT INTO ruangan (kode_ruangan, gedung, kapasitas) VALUES (?, ?, ?)";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, ruangan.getKodeRuangan());
            preparedStatement.setString(2, ruangan.getGedung());
            preparedStatement.setInt(3, ruangan.getKapasitas());
            preparedStatement.executeUpdate();
        }
    }

    public void update(Ruangan ruangan) throws SQLException {
        String sql = "UPDATE ruangan SET kode_ruangan = ?, gedung = ?, kapasitas = ? WHERE id_ruangan = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, ruangan.getKodeRuangan());
            preparedStatement.setString(2, ruangan.getGedung());
            preparedStatement.setInt(3, ruangan.getKapasitas());
            preparedStatement.setInt(4, ruangan.getIdRuangan());
            preparedStatement.executeUpdate();
        }
    }

    public void delete(int idRuangan) throws SQLException {
        String sql = "DELETE FROM ruangan WHERE id_ruangan = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, idRuangan);
            preparedStatement.executeUpdate();
        }
    }
}