package model;

public class Fakultas {

    private int idFakultas;
    private String kodeFakultas;
    private String namaFakultas;

    public Fakultas() {
    }

    public Fakultas(int idFakultas, String kodeFakultas, String namaFakultas) {
        this.idFakultas = idFakultas;
        this.kodeFakultas = kodeFakultas;
        this.namaFakultas = namaFakultas;
    }

    public int getIdFakultas() {
        return idFakultas;
    }

    public void setIdFakultas(int idFakultas) {
        this.idFakultas = idFakultas;
    }

    public String getKodeFakultas() {
        return kodeFakultas;
    }

    public void setKodeFakultas(String kodeFakultas) {
        this.kodeFakultas = kodeFakultas;
    }

    public String getNamaFakultas() {
        return namaFakultas;
    }

    public void setNamaFakultas(String namaFakultas) {
        this.namaFakultas = namaFakultas;
    }

    @Override
    public String toString() {
        return kodeFakultas + " - " + namaFakultas;
    }
}