/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package viewmodel;

import dao.UserDAO;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import model.Admin;
import model.Dosen;
import model.Mahasiswa;
import model.User;
/**
 *
 * @author robbe
 */
public class UserViewModel {
     private final UserDAO userDAO = new UserDAO();

    public List<User> getAll() throws SQLException {
        return userDAO.getAll();
    }

    public void tambah(String username, String password, String role, boolean aktif)
            throws SQLException {
        cekUsername(username);
        cekPassword(password);
        User user = buat(0, username.trim(), role);
        user.setAktif(aktif);
        try {
            userDAO.insert(user, password);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Username sudah dipakai");
        }
    }

    public void ubah(User lama, String username, boolean aktif, String passwordBaru,
                     int idUserLogin) throws SQLException {
        cekUsername(username);
        boolean gantiPassword = passwordBaru != null && !passwordBaru.isEmpty();
        if (gantiPassword) {
            cekPassword(passwordBaru); // dicek dulu sebelum ada yang disimpan
        }
        if (lama.getIdUser() == idUserLogin && !aktif) {
            throw new IllegalArgumentException("Akun yang sedang dipakai tidak bisa dinonaktifkan");
        }
        User baru = buat(lama.getIdUser(), username.trim(), lama.getRole());
        baru.setAktif(aktif);
        try {
            userDAO.update(baru);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Username sudah dipakai");
        }
        if (gantiPassword) {
            userDAO.updatePassword(lama.getIdUser(), passwordBaru);
        }
    }

    public void gantiPassword(int idUser, String passwordLama, String passwordBaru,
                              String konfirmasi) throws SQLException {
        if (passwordLama == null || passwordLama.isEmpty()) {
            throw new IllegalArgumentException("Password lama wajib diisi");
        }
        cekPassword(passwordBaru);
        if (!passwordBaru.equals(konfirmasi)) {
            throw new IllegalArgumentException("Konfirmasi password tidak sama");
        }
        if (passwordBaru.equals(passwordLama)) {
            throw new IllegalArgumentException("Password baru harus berbeda dari yang lama");
        }
        if (!userDAO.cekPassword(idUser, passwordLama)) {
            throw new IllegalArgumentException("Password lama salah");
        }
        userDAO.updatePassword(idUser, passwordBaru);
    }

    public void hapus(int idUser, int idUserLogin) throws SQLException {
        if (idUser == idUserLogin) {
            throw new IllegalArgumentException("Akun yang sedang dipakai tidak bisa dihapus");
        }
        userDAO.delete(idUser);
    }

    private User buat(int id, String username, String role) {
        return switch (role) {
            case "ADMIN" -> new Admin(id, username);
            case "DOSEN" -> new Dosen(id, username);
            case "MAHASISWA" -> new Mahasiswa(id, username);
            default -> throw new IllegalArgumentException("Pilih role");
        };
    }

    private void cekUsername(String username) {
        if (username == null || username.isBlank() || username.trim().length() > 30) {
            throw new IllegalArgumentException("Username wajib diisi, maksimal 30 karakter");
        }
    }

    private void cekPassword(String password) {
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password minimal 6 karakter");
        }
    }
}
