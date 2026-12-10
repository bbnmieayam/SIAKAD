package model;

import java.time.LocalDateTime;

public class PengumpulanTugas {
    private int idPengumpulan;
    private int idTugas;
    private int idKst;
    private LocalDateTime waktuKumpul;

    // Field tampilan (hasil JOIN)
    private String nim;
    private String namaMahasiswa;

    public PengumpulanTugas() {}

    public PengumpulanTugas(int idTugas, int idKst) {
        this.idTugas = idTugas;
        this.idKst = idKst;
        this.waktuKumpul = LocalDateTime.now();
    }

    public int getIdPengumpulan() { return idPengumpulan; }
    public void setIdPengumpulan(int idPengumpulan) { this.idPengumpulan = idPengumpulan; }
    public int getIdTugas() { return idTugas; }
    public void setIdTugas(int idTugas) { this.idTugas = idTugas; }
    public int getIdKst() { return idKst; }
    public void setIdKst(int idKst) { this.idKst = idKst; }
    public LocalDateTime getWaktuKumpul() { return waktuKumpul; }
    public void setWaktuKumpul(LocalDateTime waktuKumpul) { this.waktuKumpul = waktuKumpul; }
    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }
    public String getNamaMahasiswa() { return namaMahasiswa; }
    public void setNamaMahasiswa(String namaMahasiswa) { this.namaMahasiswa = namaMahasiswa; }
}
