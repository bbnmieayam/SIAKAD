package model;

public class Dosen {

    private int idDosen;
    private int idProdi;
    private String nidn;
    private String nama;
    private String email;

    // Akun login (tabel users); boleh kosong karena dosen tidak wajib punya akun
    private Integer idUser;

    // Hasil JOIN, hanya untuk tampilan
    private String namaProdi;

    public Dosen() {
    }

    public Dosen(int idDosen, int idProdi, String nidn, String nama, String email) {
        this.idDosen = idDosen;
        this.idProdi = idProdi;
        this.nidn = nidn;
        this.nama = nama;
        this.email = email;
    }

    public int getIdDosen() {
        return idDosen;
    }

    public void setIdDosen(int idDosen) {
        this.idDosen = idDosen;
    }

    public int getIdProdi() {
        return idProdi;
    }

    public void setIdProdi(int idProdi) {
        this.idProdi = idProdi;
    }

    public String getNidn() {
        return nidn;
    }

    public void setNidn(String nidn) {
        this.nidn = nidn;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getIdUser() {
        return idUser;
    }

    public void setIdUser(Integer idUser) {
        this.idUser = idUser;
    }

    public String getNamaProdi() {
        return namaProdi;
    }

    public void setNamaProdi(String namaProdi) {
        this.namaProdi = namaProdi;
    }

    @Override
    public String toString() {
        return nama + " (" + nidn + ")";
    }
}