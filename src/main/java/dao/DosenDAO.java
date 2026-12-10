package dao;

import config.DatabaseConnection;
import model.Dosen;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DosenDAO {

    public List<Dosen> findAll() throws SQLException {
        String sql =
            "SELECT d.id_dosen, d.id_user, d.id_prodi, d.nidn, "
            + "d.nama, d.email, p.nama_prodi "
            + "FROM dosen d "
            + "JOIN prodi p ON d.id_prodi = p.id_prodi "
            + "ORDER BY d.nama";

        List<Dosen> daftar = new ArrayList<>();

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery()
        ) {
            while (resultSet.next()) {
                Dosen dosen = new Dosen(
                    resultSet.getInt("id_dosen"),
                    resultSet.getInt("id_prodi"),
                    resultSet.getString("nidn"),
                    resultSet.getString("nama"),
                    resultSet.getString("email")
                );
                dosen.setNamaProdi(resultSet.getString("nama_prodi"));

                int idUser = resultSet.getInt("id_user");
                if (!resultSet.wasNull()) {
                    dosen.setIdUser(idUser);
                }

                daftar.add(dosen);
            }
        }

        return daftar;
    }

    // Kolom id_user tidak diisi (NULL): dosen tidak wajib punya akun.
    public int insert(Dosen dosen) throws SQLException {
        String sql =
            "INSERT INTO dosen (id_prodi, nidn, nama, email) "
            + "VALUES (?, ?, ?, ?)";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, dosen.getIdProdi());
            preparedStatement.setString(2, dosen.getNidn());
            preparedStatement.setString(3, dosen.getNama());
            preparedStatement.setString(4, dosen.getEmail());

            return preparedStatement.executeUpdate();
        }
    }

    // Kolom id_user sengaja tidak ikut diubah, supaya akun yang sudah
    // terhubung (jika ada) tidak terhapus.
    public int update(
        int idDosen,
        int idProdi,
        String nidn,
        String nama,
        String email) throws SQLException {
        String sql =
            "UPDATE dosen "
            + "SET id_prodi = ?, nidn = ?, nama = ?, email = ? "
            + "WHERE id_dosen = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, idProdi);
            preparedStatement.setString(2, nidn);
            preparedStatement.setString(3, nama);
            preparedStatement.setString(4, email);
            preparedStatement.setInt(5, idDosen);

            return preparedStatement.executeUpdate();
        }
    }

    public int delete(int idDosen) throws SQLException {
        String sql = "DELETE FROM dosen WHERE id_dosen = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, idDosen);

            return preparedStatement.executeUpdate();
        }
    }
}