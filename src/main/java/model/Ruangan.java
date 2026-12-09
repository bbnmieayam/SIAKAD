package model;

public class Ruangan {

    private int idRuangan;
    private String kodeRuangan;
    private String gedung;
    private int kapasitas;

    public Ruangan() {
    }

    public Ruangan(int idRuangan, String kodeRuangan, String gedung, int kapasitas) {
        this.idRuangan = idRuangan;
        this.kodeRuangan = kodeRuangan;
        this.gedung = gedung;
        this.kapasitas = kapasitas;
    }

    public int getIdRuangan() {
        return idRuangan;
    }

    public void setIdRuangan(int idRuangan) {
        this.idRuangan = idRuangan;
    }

    public String getKodeRuangan() {
        return kodeRuangan;
    }

    public void setKodeRuangan(String kodeRuangan) {
        this.kodeRuangan = kodeRuangan;
    }

    public String getGedung() {
        return gedung;
    }

    public void setGedung(String gedung) {
        this.gedung = gedung;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public void setKapasitas(int kapasitas) {
        this.kapasitas = kapasitas;
    }

    @Override
    public String toString() {
        return kodeRuangan + " - " + gedung + " (" + kapasitas + " kursi)";
    }
}