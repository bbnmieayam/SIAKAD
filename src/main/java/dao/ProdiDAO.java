package dao;

import config.DatabaseConnection;
import model.Prodi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdiDAO {

    public List<Prodi> findAll() throws SQLException {
        String sql =
            "SELECT p.id_prodi, p.id_fakultas, p.kode_prodi, "
            + "p.nama_prodi, p.jenjang, f.nama_fakultas "
            + "FROM prodi p "
            + "JOIN fakultas f ON p.id_fakultas = f.id_fakultas "
            + "ORDER BY f.nama_fakultas, p.kode_prodi";

        List<Prodi> daftar = new ArrayList<>();

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery()
        ) {
            while (resultSet.next()) {
                Prodi prodi = new Prodi(
                    resultSet.getInt("id_prodi"),
                    resultSet.getInt("id_fakultas"),
                    resultSet.getString("kode_prodi"),
                    resultSet.getString("nama_prodi"),
                    resultSet.getString("jenjang")
                );
                prodi.setNamaFakultas(resultSet.getString("nama_fakultas"));

                daftar.add(prodi);
            }
        }

        return daftar;
    }

    public int insert(Prodi prodi) throws SQLException {
        String sql =
            "INSERT INTO prodi "
            + "(id_fakultas, kode_prodi, nama_prodi, jenjang) "
            + "VALUES (?, ?, ?, ?)";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, prodi.getIdFakultas());
            preparedStatement.setString(2, prodi.getKodeProdi());
            preparedStatement.setString(3, prodi.getNamaProdi());
            preparedStatement.setString(4, prodi.getJenjang());

            return preparedStatement.executeUpdate();
        }
    }

    public int update(
        int idProdi,
        int idFakultas,
        String kodeProdi,
        String namaProdi,
        String jenjang) throws SQLException {
        String sql =
            "UPDATE prodi "
            + "SET id_fakultas = ?, kode_prodi = ?, nama_prodi = ?, jenjang = ? "
            + "WHERE id_prodi = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, idFakultas);
            preparedStatement.setString(2, kodeProdi);
            preparedStatement.setString(3, namaProdi);
            preparedStatement.setString(4, jenjang);
            preparedStatement.setInt(5, idProdi);

            return preparedStatement.executeUpdate();
        }
    }

    public int delete(int idProdi) throws SQLException {
        String sql = "DELETE FROM prodi WHERE id_prodi = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, idProdi);

            return preparedStatement.executeUpdate();
        }
    }
}