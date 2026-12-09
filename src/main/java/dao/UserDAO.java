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
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Admin;
import model.Dosen;
import model.Mahasiswa;
import model.User;
import util.PasswordUtil;
/**
 *
 * @author robbe
 */
public class UserDAO {
     public User login(String username, String password) throws SQLException {
        String sql = "SELECT id_user, username, role, aktif FROM users "
                   + "WHERE username = ? AND password_hash = ? AND aktif = TRUE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<User> getAll() throws SQLException {
        String sql = "SELECT id_user, username, role, aktif FROM users ORDER BY username";
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public int insert(User user, String password) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, role, aktif) "
                   + "VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, PasswordUtil.hash(password));
            ps.setString(3, user.getRole());
            ps.setBoolean(4, user.isAktif());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public void update(User user) throws SQLException {
        String sql = "UPDATE users SET username = ?, aktif = ? WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setBoolean(2, user.isAktif());
            ps.setInt(3, user.getIdUser());
            ps.executeUpdate();
        }
    }

    public void updatePassword(int idUser, String passwordBaru) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(passwordBaru));
            ps.setInt(2, idUser);
            ps.executeUpdate();
        }
    }

    public boolean cekPassword(int idUser, String password) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE id_user = ? AND password_hash = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ps.setString(2, PasswordUtil.hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void delete(int idUser) throws SQLException {
        String sql = "DELETE FROM users WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ps.executeUpdate();
        }
    }

    private User map(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_user");
        String username = rs.getString("username");
        User user = switch (rs.getString("role")) {
            case "ADMIN" -> new Admin(id, username);
            case "DOSEN" -> new Dosen(id, username);
            case "MAHASISWA" -> new Mahasiswa(id, username);
            default -> throw new SQLException("Role tidak dikenal");
        };
        user.setAktif(rs.getBoolean("aktif"));
        return user;
    }
}

