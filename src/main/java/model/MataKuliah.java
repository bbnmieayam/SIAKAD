package model;

public class MataKuliah {

    private int idMk;
    private int idProdi;
    private String kodeMk;
    private String namaMk;
    private int sks;

    // Hasil JOIN, hanya untuk tampilan
    private String namaProdi;

    public MataKuliah() {
    }

    public MataKuliah(int idMk, int idProdi, String kodeMk, String namaMk, int sks) {
        this.idMk = idMk;
        this.idProdi = idProdi;
        this.kodeMk = kodeMk;
        this.namaMk = namaMk;
        this.sks = sks;
    }

    public int getIdMk() {
        return idMk;
    }

    public void setIdMk(int idMk) {
        this.idMk = idMk;
    }

    public int getIdProdi() {
        return idProdi;
    }

    public void setIdProdi(int idProdi) {
        this.idProdi = idProdi;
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

    public int getSks() {
        return sks;
    }

    public void setSks(int sks) {
        this.sks = sks;
    }

    public String getNamaProdi() {
        return namaProdi;
    }

    public void setNamaProdi(String namaProdi) {
        this.namaProdi = namaProdi;
    }

    @Override
    public String toString() {
        return kodeMk + " - " + namaMk + " (" + sks + " SKS)";
    }
}