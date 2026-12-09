/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package viewmodel;
import dao.DosenDAO;
import dao.UserDAO;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import model.Dosen;
import model.User;
/**
 *
 * @author robbe
 */
public class DosenViewModel {
     private final DosenDAO dosenDAO = new DosenDAO();
    private final UserDAO userDAO = new UserDAO();

    public List<Dosen> getAll() throws SQLException {
        return dosenDAO.getAll();
    }

    public Dosen getByIdUser(int idUser) throws SQLException {
        return dosenDAO.getByIdUser(idUser);
    }

    public void tambah(int idUser, int idProdi, String nidn, String nama, String email) throws SQLException {
        Dosen data = validasi(0, idUser, idProdi, nidn, nama, email);
        try {
            dosenDAO.insert(data);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Gagal simpan: NIDN atau akun sudah dipakai, atau prodi tidak ada");
        }
    }

    public void ubah(int idDosen, int idUser, int idProdi, String nidn, String nama, String email) throws SQLException {
        Dosen data = validasi(idDosen, idUser, idProdi, nidn, nama, email);
        try {
            dosenDAO.update(data);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Gagal simpan: NIDN atau akun sudah dipakai, atau prodi tidak ada");
        }
    }

    public void hapus(int idDosen) throws SQLException {
        try {
            dosenDAO.delete(idDosen);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Data masih dipakai, tidak bisa dihapus");
        }
    }

    private Dosen validasi(int idDosen, int idUser, int idProdi, String nidn, String nama, String email) throws SQLException {
        if (idProdi <= 0) {
            throw new IllegalArgumentException("Pilih program studi");
        }
        if (nidn == null || nidn.isBlank() || nidn.trim().length() > 20) {
            throw new IllegalArgumentException("NIDN wajib diisi, maksimal 20 karakter");
        }
        if (nama == null || nama.isBlank() || nama.trim().length() > 100) {
            throw new IllegalArgumentException("Nama wajib diisi, maksimal 100 karakter");
        }
        String surel = email == null ? "" : email.trim();
        if (!surel.isEmpty() && (surel.length() > 100 || !surel.matches("[^@ ]+@[^@ ]+[.][^@ ]+"))) {
            throw new IllegalArgumentException("Format email salah");
        }
        if (idUser != 0) {
            cekRole(idUser);
        }
        return new Dosen(idDosen, idUser, idProdi, nidn.trim(), nama.trim(), surel.isEmpty() ? null : surel);
    }

    private void cekRole(int idUser) throws SQLException {
        for (User user : userDAO.getAll()) {
            if (user.getIdUser() == idUser && user.getRole().equals("DOSEN")) {
                return;
            }
        }
        throw new IllegalArgumentException("Akun yang dipilih bukan akun dosen");
    }
}
