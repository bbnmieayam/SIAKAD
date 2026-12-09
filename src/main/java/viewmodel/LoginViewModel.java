/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package viewmodel;

import dao.UserDAO;
import java.sql.SQLException;
import model.User;
/**
 *
 * @author robbe
 */
public class LoginViewModel {
    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Username dan password wajib diisi");
        }
        User user = userDAO.login(username.trim(), password);
        if (user == null) {
            throw new IllegalArgumentException("Username atau password salah, atau akun tidak aktif");
        }
        return user;
    }
}
