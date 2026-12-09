/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package viewmodel;

import dao.MahasiswaDAO;
import dao.UserDAO;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import model.Mahasiswa;
import model.User;
/**
 *
 * @author robbe
 */
public class MahasiswaViewModel {
     private final MahasiswaDAO mahasiswaDAO = new MahasiswaDAO();
    private final UserDAO userDAO = new UserDAO();

    public List<Mahasiswa> getAll() throws SQLException {
        return mahasiswaDAO.getAll();
    }

    public Mahasiswa getByIdUser(int idUser) throws SQLException {
        return mahasiswaDAO.getByIdUser(idUser);
    }

    public void tambah(int idUser, int idProdi, String nim, String nama, String angkatan, String email) throws SQLException {
        Mahasiswa data = validasi(0, idUser, idProdi, nim, nama, angkatan, email);
        try {
            mahasiswaDAO.insert(data);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Gagal simpan: NIM atau akun sudah dipakai, atau prodi tidak ada");
        }
    }

    public void ubah(int idMahasiswa, int idUser, int idProdi, String nim, String nama, String angkatan, String email) throws SQLException {
        Mahasiswa data = validasi(idMahasiswa, idUser, idProdi, nim, nama, angkatan, email);
        try {
            mahasiswaDAO.update(data);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Gagal simpan: NIM atau akun sudah dipakai, atau prodi tidak ada");
        }
    }

    public void hapus(int idMahasiswa) throws SQLException {
        try {
            mahasiswaDAO.delete(idMahasiswa);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Data masih dipakai, tidak bisa dihapus");
        }
    }

    private Mahasiswa validasi(int idMahasiswa, int idUser, int idProdi, String nim, String nama, String angkatan, String email) throws SQLException {
        if (idProdi <= 0) {
            throw new IllegalArgumentException("Pilih program studi");
        }
        if (nim == null || nim.isBlank() || nim.trim().length() > 15) {
            throw new IllegalArgumentException("NIM wajib diisi, maksimal 15 karakter");
        }
        if (nama == null || nama.isBlank() || nama.trim().length() > 100) {
            throw new IllegalArgumentException("Nama wajib diisi, maksimal 100 karakter");
        }
        String surel = email == null ? "" : email.trim();
        if (!surel.isEmpty() && (surel.length() > 100 || !surel.matches("[^@ ]+@[^@ ]+[.][^@ ]+"))) {
            throw new IllegalArgumentException("Format email salah");
        }
        int tahun;
        try {
            tahun = Integer.parseInt(angkatan.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Angkatan harus berupa angka tahun");
        }
        if (tahun < 1950 || tahun > 2100) {
            throw new IllegalArgumentException("Tahun angkatan tidak wajar");
        }
        if (idUser != 0) {
            cekRole(idUser);
        }
        return new Mahasiswa(idMahasiswa, idUser, idProdi, nim.trim(), nama.trim(), tahun, surel.isEmpty() ? null : surel);
    }

    private void cekRole(int idUser) throws SQLException {
        for (User user : userDAO.getAll()) {
            if (user.getIdUser() == idUser && user.getRole().equals("MAHASISWA")) {
                return;
            }
        }
        throw new IllegalArgumentException("Akun yang dipilih bukan akun mahasiswa");
    }
}
