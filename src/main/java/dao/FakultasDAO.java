package dao;

import config.DatabaseConnection;
import model.Fakultas;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FakultasDAO {

    public List<Fakultas> findAll() throws SQLException {
        String sql =
            "SELECT id_fakultas, kode_fakultas, nama_fakultas "
            + "FROM fakultas "
            + "ORDER BY kode_fakultas";

        List<Fakultas> daftar = new ArrayList<>();

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery()
        ) {
            while (resultSet.next()) {
                Fakultas fakultas = new Fakultas(
                    resultSet.getInt("id_fakultas"),
                    resultSet.getString("kode_fakultas"),
                    resultSet.getString("nama_fakultas")
                );

                daftar.add(fakultas);
            }
        }

        return daftar;
    }

    public int insert(Fakultas fakultas) throws SQLException {
        String sql =
            "INSERT INTO fakultas (kode_fakultas, nama_fakultas) "
            + "VALUES (?, ?)";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, fakultas.getKodeFakultas());
            preparedStatement.setString(2, fakultas.getNamaFakultas());

            return preparedStatement.executeUpdate();
        }
    }

    public int update(
        int idFakultas,
        String kodeFakultas,
        String namaFakultas) throws SQLException {
        String sql =
            "UPDATE fakultas "
            + "SET kode_fakultas = ?, nama_fakultas = ? "
            + "WHERE id_fakultas = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, kodeFakultas);
            preparedStatement.setString(2, namaFakultas);
            preparedStatement.setInt(3, idFakultas);

            return preparedStatement.executeUpdate();
        }
    }

    public int delete(int idFakultas) throws SQLException {
        String sql = "DELETE FROM fakultas WHERE id_fakultas = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, idFakultas);

            return preparedStatement.executeUpdate();
        }
    }
}