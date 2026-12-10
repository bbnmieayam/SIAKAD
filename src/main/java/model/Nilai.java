package model;

import java.math.BigDecimal;
import java.math.RoundingMode;


public class Nilai {
    // Bobot nilai akhir (ubah sesuai kebijakan kampus)
    public static final BigDecimal BOBOT_TUGAS = new BigDecimal("0.30");
    public static final BigDecimal BOBOT_UTS   = new BigDecimal("0.30");
    public static final BigDecimal BOBOT_UAS   = new BigDecimal("0.40");

    private int idNilai;
    private int idKst;
    private BigDecimal nilaiTugas;
    private BigDecimal nilaiUts;
    private BigDecimal nilaiUas;

    // Field tampilan (hasil JOIN)
    private String nim;
    private String namaMahasiswa;
    private String namaMk;

    public Nilai() {}

    public Nilai(int idKst, BigDecimal nilaiTugas, BigDecimal nilaiUts, BigDecimal nilaiUas) {
        this.idKst = idKst;
        this.nilaiTugas = nilaiTugas;
        this.nilaiUts = nilaiUts;
        this.nilaiUas = nilaiUas;
    }


    public BigDecimal getNilaiAkhir() {
        if (nilaiTugas == null || nilaiUts == null || nilaiUas == null) return null;
        return nilaiTugas.multiply(BOBOT_TUGAS)
                .add(nilaiUts.multiply(BOBOT_UTS))
                .add(nilaiUas.multiply(BOBOT_UAS))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public String getHuruf() {
        BigDecimal n = getNilaiAkhir();
        if (n == null) return "-";
        double v = n.doubleValue();
        if (v >= 85) return "A";
        if (v >= 75) return "B";
        if (v >= 60) return "C";
        if (v >= 50) return "D";
        return "E";
    }

    public int getIdNilai() { return idNilai; }
    public void setIdNilai(int idNilai) { this.idNilai = idNilai; }
    public int getIdKst() { return idKst; }
    public void setIdKst(int idKst) { this.idKst = idKst; }
    public BigDecimal getNilaiTugas() { return nilaiTugas; }
    public void setNilaiTugas(BigDecimal nilaiTugas) { this.nilaiTugas = nilaiTugas; }
    public BigDecimal getNilaiUts() { return nilaiUts; }
    public void setNilaiUts(BigDecimal nilaiUts) { this.nilaiUts = nilaiUts; }
    public BigDecimal getNilaiUas() { return nilaiUas; }
    public void setNilaiUas(BigDecimal nilaiUas) { this.nilaiUas = nilaiUas; }
    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }
    public String getNamaMahasiswa() { return namaMahasiswa; }
    public void setNamaMahasiswa(String namaMahasiswa) { this.namaMahasiswa = namaMahasiswa; }
    public String getNamaMk() { return namaMk; }
    public void setNamaMk(String namaMk) { this.namaMk = namaMk; }
}
