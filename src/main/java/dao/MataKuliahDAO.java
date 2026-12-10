package dao;

import config.DatabaseConnection;
import model.MataKuliah;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MataKuliahDAO {

    public List<MataKuliah> findAll() throws SQLException {
        String sql =
            "SELECT m.id_mk, m.id_prodi, m.kode_mk, m.nama_mk, "
            + "m.sks, p.nama_prodi "
            + "FROM mata_kuliah m "
            + "JOIN prodi p ON m.id_prodi = p.id_prodi "
            + "ORDER BY p.nama_prodi, m.kode_mk";

        List<MataKuliah> daftar = new ArrayList<>();

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery()
        ) {
            while (resultSet.next()) {
                MataKuliah mk = new MataKuliah(
                    resultSet.getInt("id_mk"),
                    resultSet.getInt("id_prodi"),
                    resultSet.getString("kode_mk"),
                    resultSet.getString("nama_mk"),
                    resultSet.getInt("sks")
                );
                mk.setNamaProdi(resultSet.getString("nama_prodi"));

                daftar.add(mk);
            }
        }

        return daftar;
    }

    public int insert(MataKuliah mk) throws SQLException {
        String sql =
            "INSERT INTO mata_kuliah "
            + "(id_prodi, kode_mk, nama_mk, sks) "
            + "VALUES (?, ?, ?, ?)";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, mk.getIdProdi());
            preparedStatement.setString(2, mk.getKodeMk());
            preparedStatement.setString(3, mk.getNamaMk());
            preparedStatement.setInt(4, mk.getSks());

            return preparedStatement.executeUpdate();
        }
    }

    public int update(
        int idMk,
        int idProdi,
        String kodeMk,
        String namaMk,
        int sks) throws SQLException {
        String sql =
            "UPDATE mata_kuliah "
            + "SET id_prodi = ?, kode_mk = ?, nama_mk = ?, sks = ? "
            + "WHERE id_mk = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, idProdi);
            preparedStatement.setString(2, kodeMk);
            preparedStatement.setString(3, namaMk);
            preparedStatement.setInt(4, sks);
            preparedStatement.setInt(5, idMk);

            return preparedStatement.executeUpdate();
        }
    }

    public int delete(int idMk) throws SQLException {
        String sql = "DELETE FROM mata_kuliah WHERE id_mk = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, idMk);

            return preparedStatement.executeUpdate();
        }
    }
}