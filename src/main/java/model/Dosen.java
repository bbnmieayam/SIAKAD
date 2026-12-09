/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author robbe
 */
public class Dosen extends User {
    private int idDosen;
    private int idProdi;
    private String nidn;
    private String nama;
    private String email;

    public Dosen(int idUser, String username) {
        super(idUser, username);
    }

    public Dosen(int idDosen, int idUser, int idProdi, String nidn, String nama, String email) {
        super(idUser, null);
        this.idDosen = idDosen;
        this.idProdi = idProdi;
        this.nidn = nidn;
        this.nama = nama;
        this.email = email;
    }

    public int getIdDosen() {
        return idDosen;
    }

    public int getIdProdi() {
        return idProdi;
    }

    public String getNidn() {
        return nidn;
    }

    public String getNama() {
        return nama;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String getRole() {
        return "DOSEN";
    }
}
