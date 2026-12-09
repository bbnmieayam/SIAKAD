/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Dosen;
/**
 *
 * @author robbe
 */
public class DosenDAO {
    public List<Dosen> getAll() throws SQLException {
        String sql = "SELECT * FROM dosen ORDER BY nama";
        List<Dosen> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    // untuk mencari data milik user yang sedang login
    public Dosen getByIdUser(int idUser) throws SQLException {
        String sql = "SELECT * FROM dosen WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void insert(Dosen dosen) throws SQLException {
        String sql = "INSERT INTO dosen (id_user, id_prodi, nidn, nama, email) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, dosen);
            ps.executeUpdate();
        }
    }

    public void update(Dosen dosen) throws SQLException {
        String sql = "UPDATE dosen SET id_user = ?, id_prodi = ?, nidn = ?, "
                   + "nama = ?, email = ? WHERE id_dosen = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, dosen);
            ps.setInt(6, dosen.getIdDosen());
            ps.executeUpdate();
        }
    }

    public void delete(int idDosen) throws SQLException {
        String sql = "DELETE FROM dosen WHERE id_dosen = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDosen);
            ps.executeUpdate();
        }
    }

    private void isiParameter(PreparedStatement ps, Dosen dosen) throws SQLException {
        if (dosen.getIdUser() == 0) {
            ps.setNull(1, Types.INTEGER); // belum punya akun
        } else {
            ps.setInt(1, dosen.getIdUser());
        }
        ps.setInt(2, dosen.getIdProdi());
        ps.setString(3, dosen.getNidn());
        ps.setString(4, dosen.getNama());
        ps.setString(5, dosen.getEmail());
    }

    private Dosen map(ResultSet rs) throws SQLException {
        return new Dosen(
                rs.getInt("id_dosen"),
                rs.getInt("id_user"),
                rs.getInt("id_prodi"),
                rs.getString("nidn"),
                rs.getString("nama"),
                rs.getString("email"));
    }
}
