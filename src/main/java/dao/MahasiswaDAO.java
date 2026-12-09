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
import model.Mahasiswa;
/**
 *
 * @author robbe
 */
public class MahasiswaDAO {
    public List<Mahasiswa> getAll() throws SQLException {
        String sql = "SELECT * FROM mahasiswa ORDER BY nama";
        List<Mahasiswa> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Mahasiswa getByIdUser(int idUser) throws SQLException {
        String sql = "SELECT * FROM mahasiswa WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void insert(Mahasiswa mahasiswa) throws SQLException {
        String sql = "INSERT INTO mahasiswa (id_user, id_prodi, nim, nama, angkatan, email) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, mahasiswa);
            ps.executeUpdate();
        }
    }

    public void update(Mahasiswa mahasiswa) throws SQLException {
        String sql = "UPDATE mahasiswa SET id_user = ?, id_prodi = ?, nim = ?, "
                   + "nama = ?, angkatan = ?, email = ? WHERE id_mahasiswa = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, mahasiswa);
            ps.setInt(7, mahasiswa.getIdMahasiswa());
            ps.executeUpdate();
        }
    }

    public void delete(int idMahasiswa) throws SQLException {
        String sql = "DELETE FROM mahasiswa WHERE id_mahasiswa = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMahasiswa);
            ps.executeUpdate();
        }
    }

    private void isiParameter(PreparedStatement ps, Mahasiswa mahasiswa) throws SQLException {
        if (mahasiswa.getIdUser() == 0) {
            ps.setNull(1, Types.INTEGER); 
        } else {
            ps.setInt(1, mahasiswa.getIdUser());
        }
        ps.setInt(2, mahasiswa.getIdProdi());
        ps.setString(3, mahasiswa.getNim());
        ps.setString(4, mahasiswa.getNama());
        ps.setInt(5, mahasiswa.getAngkatan());
        ps.setString(6, mahasiswa.getEmail());
    }

    private Mahasiswa map(ResultSet rs) throws SQLException {
        return new Mahasiswa(
                rs.getInt("id_mahasiswa"),
                rs.getInt("id_user"),
                rs.getInt("id_prodi"),
                rs.getString("nim"),
                rs.getString("nama"),
                rs.getInt("angkatan"),
                rs.getString("email"));
    }
}
