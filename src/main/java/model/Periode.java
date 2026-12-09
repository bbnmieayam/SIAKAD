package model;

import java.time.LocalDate;

public class Periode {

    private int idPeriode;
    private String tahunAjaran;   // contoh: 2026/2027
    private String semester;      // GANJIL, GENAP, ANTARA
    private LocalDate tglMulai;
    private LocalDate tglSelesai;
    private boolean aktif;

    public Periode() {
    }

    public Periode(int idPeriode, String tahunAjaran, String semester,
            LocalDate tglMulai, LocalDate tglSelesai, boolean aktif) {
        this.idPeriode = idPeriode;
        this.tahunAjaran = tahunAjaran;
        this.semester = semester;
        this.tglMulai = tglMulai;
        this.tglSelesai = tglSelesai;
        this.aktif = aktif;
    }

    public int getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode(int idPeriode) {
        this.idPeriode = idPeriode;
    }

    public String getTahunAjaran() {
        return tahunAjaran;
    }

    public void setTahunAjaran(String tahunAjaran) {
        this.tahunAjaran = tahunAjaran;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public LocalDate getTglMulai() {
        return tglMulai;
    }

    public void setTglMulai(LocalDate tglMulai) {
        this.tglMulai = tglMulai;
    }

    public LocalDate getTglSelesai() {
        return tglSelesai;
    }

    public void setTglSelesai(LocalDate tglSelesai) {
        this.tglSelesai = tglSelesai;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    @Override
    public String toString() {
        return tahunAjaran + " " + semester;
    }
}