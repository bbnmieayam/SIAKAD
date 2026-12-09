package model;

import java.time.LocalTime;

public class Jadwal {

    private int idJadwal;
    private int idMk;
    private int idDosen;
    private int idPeriode;
    private int idRuangan;
    private String kelas;
    private String hari;          // SENIN ... SABTU
    private LocalTime jamMulai;
    private LocalTime jamSelesai;
    private int kuota;

    // Hasil JOIN, hanya untuk tampilan
    private String kodeMk;
    private String namaMk;
    private String namaDosen;
    private String periode;
    private String kodeRuangan;

    public Jadwal() {
    }

    public Jadwal(int idJadwal, int idMk, int idDosen, int idPeriode, int idRuangan,
            String kelas, String hari, LocalTime jamMulai, LocalTime jamSelesai, int kuota) {
        this.idJadwal = idJadwal;
        this.idMk = idMk;
        this.idDosen = idDosen;
        this.idPeriode = idPeriode;
        this.idRuangan = idRuangan;
        this.kelas = kelas;
        this.hari = hari;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.kuota = kuota;
    }

    public int getIdJadwal() {
        return idJadwal;
    }

    public void setIdJadwal(int idJadwal) {
        this.idJadwal = idJadwal;
    }

    public int getIdMk() {
        return idMk;
    }

    public void setIdMk(int idMk) {
        this.idMk = idMk;
    }

    public int getIdDosen() {
        return idDosen;
    }

    public void setIdDosen(int idDosen) {
        this.idDosen = idDosen;
    }

    public int getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode(int idPeriode) {
        this.idPeriode = idPeriode;
    }

    public int getIdRuangan() {
        return idRuangan;
    }

    public void setIdRuangan(int idRuangan) {
        this.idRuangan = idRuangan;
    }

    public String getKelas() {
        return kelas;
    }

    public void setKelas(String kelas) {
        this.kelas = kelas;
    }

    public String getHari() {
        return hari;
    }

    public void setHari(String hari) {
        this.hari = hari;
    }

    public LocalTime getJamMulai() {
        return jamMulai;
    }

    public void setJamMulai(LocalTime jamMulai) {
        this.jamMulai = jamMulai;
    }

    public LocalTime getJamSelesai() {
        return jamSelesai;
    }

    public void setJamSelesai(LocalTime jamSelesai) {
        this.jamSelesai = jamSelesai;
    }

    public int getKuota() {
        return kuota;
    }

    public void setKuota(int kuota) {
        this.kuota = kuota;
    }

    public String getKodeMk() {
        return kodeMk;
    }

    public void setKodeMk(String kodeMk) {
        this.kodeMk = kodeMk;
    }

    public String getNamaMk() {
        return namaMk;
    }

    public void setNamaMk(String namaMk) {
        this.namaMk = namaMk;
    }

    public String getNamaDosen() {
        return namaDosen;
    }

    public void setNamaDosen(String namaDosen) {
        this.namaDosen = namaDosen;
    }

    public String getPeriode() {
        return periode;
    }

    public void setPeriode(String periode) {
        this.periode = periode;
    }

    public String getKodeRuangan() {
        return kodeRuangan;
    }

    public void setKodeRuangan(String kodeRuangan) {
        this.kodeRuangan = kodeRuangan;
    }

    @Override
    public String toString() {
        return kodeMk + " " + kelas + " - " + hari;
    }

    /** Item sederhana (id + label) untuk ComboBox, mis. daftar dosen. */
    public static class Pilihan {

        private final int id;
        private final String label;

        public Pilihan(int id, String label) {
            this.id = id;
            this.label = label;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}