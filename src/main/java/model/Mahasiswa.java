/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author robbe
 */
public class Mahasiswa extends User {
    private int idMahasiswa;
    private int idProdi;
    private String nim;
    private String nama;
    private int angkatan;
    private String email;

    public Mahasiswa(int idUser, String username) {
        super(idUser, username);
    }

    public Mahasiswa(int idMahasiswa, int idUser, int idProdi, String nim, String nama, int angkatan, String email) {
        super(idUser, null);
        this.idMahasiswa = idMahasiswa;
        this.idProdi = idProdi;
        this.nim = nim;
        this.nama = nama;
        this.angkatan = angkatan;
        this.email = email;
    }

    public int getIdMahasiswa() {
        return idMahasiswa;
    }

    public int getIdProdi() {
        return idProdi;
    }

    public String getNim() {
        return nim;
    }

    public String getNama() {
        return nama;
    }

    public int getAngkatan() {
        return angkatan;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String getRole() {
        return "MAHASISWA";
    }
}
