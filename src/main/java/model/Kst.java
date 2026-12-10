package model;

import java.time.LocalDateTime;


public class Kst {
    private int idKst;
    private int idMahasiswa;
    private int idJadwal;
    private LocalDateTime tglAmbil;

    // Field tampilan (hasil JOIN, tidak disimpan di tabel kst)
    private String kodeMk;
    private String namaMk;
    private int sks;
    private String kelas;

    public Kst() {}

    public Kst(int idMahasiswa, int idJadwal) {
        this.idMahasiswa = idMahasiswa;
        this.idJadwal = idJadwal;
        this.tglAmbil = LocalDateTime.now();
    }

    public int getIdKst() { return idKst; }
    public void setIdKst(int idKst) { this.idKst = idKst; }
    public int getIdMahasiswa() { return idMahasiswa; }
    public void setIdMahasiswa(int idMahasiswa) { this.idMahasiswa = idMahasiswa; }
    public int getIdJadwal() { return idJadwal; }
    public void setIdJadwal(int idJadwal) { this.idJadwal = idJadwal; }
    public LocalDateTime getTglAmbil() { return tglAmbil; }
    public void setTglAmbil(LocalDateTime tglAmbil) { this.tglAmbil = tglAmbil; }
    public String getKodeMk() { return kodeMk; }
    public void setKodeMk(String kodeMk) { this.kodeMk = kodeMk; }
    public String getNamaMk() { return namaMk; }
    public void setNamaMk(String namaMk) { this.namaMk = namaMk; }
    public int getSks() { return sks; }
    public void setSks(int sks) { this.sks = sks; }
    public String getKelas() { return kelas; }
    public void setKelas(String kelas) { this.kelas = kelas; }

    @Override
    public String toString() { return kodeMk + " - " + namaMk + " (" + kelas + ")"; }
}
