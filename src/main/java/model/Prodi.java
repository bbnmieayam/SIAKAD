package model;

public class Prodi {

    private int idProdi;
    private int idFakultas;
    private String kodeProdi;
    private String namaProdi;
    private String jenjang; // D3, S1, S2

    // Hasil JOIN, hanya untuk tampilan
    private String namaFakultas;

    public Prodi() {
    }

    public Prodi(int idProdi, int idFakultas, String kodeProdi, String namaProdi, String jenjang) {
        this.idProdi = idProdi;
        this.idFakultas = idFakultas;
        this.kodeProdi = kodeProdi;
        this.namaProdi = namaProdi;
        this.jenjang = jenjang;
    }

    public int getIdProdi() {
        return idProdi;
    }

    public void setIdProdi(int idProdi) {
        this.idProdi = idProdi;
    }

    public int getIdFakultas() {
        return idFakultas;
    }

    public void setIdFakultas(int idFakultas) {
        this.idFakultas = idFakultas;
    }

    public String getKodeProdi() {
        return kodeProdi;
    }

    public void setKodeProdi(String kodeProdi) {
        this.kodeProdi = kodeProdi;
    }

    public String getNamaProdi() {
        return namaProdi;
    }

    public void setNamaProdi(String namaProdi) {
        this.namaProdi = namaProdi;
    }

    public String getJenjang() {
        return jenjang;
    }

    public void setJenjang(String jenjang) {
        this.jenjang = jenjang;
    }

    public String getNamaFakultas() {
        return namaFakultas;
    }

    public void setNamaFakultas(String namaFakultas) {
        this.namaFakultas = namaFakultas;
    }

    @Override
    public String toString() {
        return kodeProdi + " - " + namaProdi + " (" + jenjang + ")";
    }
}