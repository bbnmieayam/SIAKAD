package model;

import java.time.LocalDateTime;

public class Tugas {
    private int idTugas;
    private int idJadwal;
    private String judul;
    private String deskripsi;
    private LocalDateTime tglDibuat;
    private LocalDateTime batasKumpul;

    // Field tampilan (hasil JOIN)
    private String namaMk;

    public Tugas() {}

    public Tugas(int idJadwal, String judul, String deskripsi, LocalDateTime batasKumpul) {
        this.idJadwal = idJadwal;
        this.judul = judul;
        this.deskripsi = deskripsi;
        this.tglDibuat = LocalDateTime.now();
        this.batasKumpul = batasKumpul;
    }

    public boolean isTerlambat() {
        return batasKumpul != null && LocalDateTime.now().isAfter(batasKumpul);
    }

    public int getIdTugas() { return idTugas; }
    public void setIdTugas(int idTugas) { this.idTugas = idTugas; }
    public int getIdJadwal() { return idJadwal; }
    public void setIdJadwal(int idJadwal) { this.idJadwal = idJadwal; }
    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public LocalDateTime getTglDibuat() { return tglDibuat; }
    public void setTglDibuat(LocalDateTime tglDibuat) { this.tglDibuat = tglDibuat; }
    public LocalDateTime getBatasKumpul() { return batasKumpul; }
    public void setBatasKumpul(LocalDateTime batasKumpul) { this.batasKumpul = batasKumpul; }
    public String getNamaMk() { return namaMk; }
    public void setNamaMk(String namaMk) { this.namaMk = namaMk; }

    @Override
    public String toString() { return judul; }
}
