package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Nilai {
    // Bobot nilai akhir (ubah sesuai kebijakan kampus)
    public static final BigDecimal BOBOT_TUGAS = new BigDecimal("0.30");
    public static final BigDecimal BOBOT_UTS = new BigDecimal("0.30");
    public static final BigDecimal BOBOT_UAS = new BigDecimal("0.40");

    // Data tabel nilai
    private int idNilai;
    private int idKst;
    private BigDecimal nilaiTugas;
    private BigDecimal nilaiUts;
    private BigDecimal nilaiUas;

    // Data tambahan dari JOIN (hanya untuk tampilan, tidak disimpan di tabel nilai)
    private String nim;
    private String namaMahasiswa;
    private String namaMk;
    private int sks;

    public Nilai() {
    }

    public Nilai(int idKst, BigDecimal nilaiTugas, BigDecimal nilaiUts, BigDecimal nilaiUas) {
        this.idKst = idKst;
        this.nilaiTugas = nilaiTugas;
        this.nilaiUts = nilaiUts;
        this.nilaiUas = nilaiUas;
    }

    // Nilai akhir = 30% tugas + 30% UTS + 40% UAS
    // Hasilnya null kalau salah satu nilai belum diisi
    public BigDecimal getNilaiAkhir() {
        if (nilaiTugas == null || nilaiUts == null || nilaiUas == null) {
            return null;
        }

        BigDecimal bagianTugas = nilaiTugas.multiply(BOBOT_TUGAS);
        BigDecimal bagianUts = nilaiUts.multiply(BOBOT_UTS);
        BigDecimal bagianUas = nilaiUas.multiply(BOBOT_UAS);

        return bagianTugas.add(bagianUts).add(bagianUas)
                .setScale(2, RoundingMode.HALF_UP);
    }

    // Huruf mutu dari nilai akhir: "-" kalau nilai akhir belum ada
    public String getHuruf() {
        BigDecimal nilaiAkhir = getNilaiAkhir();
        if (nilaiAkhir == null) {
            return "-";
        }

        double angka = nilaiAkhir.doubleValue();
        if (angka >= 85) {
            return "A";
        } else if (angka >= 75) {
            return "B";
        } else if (angka >= 60) {
            return "C";
        } else if (angka >= 50) {
            return "D";
        } else {
            return "E";
        }
    }

    // Bobot huruf untuk hitung IPK: A=4, B=3, C=2, D=1, E=0
    // Hasilnya null kalau nilai belum lengkap
    public Integer getBobot() {
        String huruf = getHuruf();
        if (huruf.equals("A")) {
            return 4;
        } else if (huruf.equals("B")) {
            return 3;
        } else if (huruf.equals("C")) {
            return 2;
        } else if (huruf.equals("D")) {
            return 1;
        } else if (huruf.equals("E")) {
            return 0;
        } else {
            return null;
        }
    }

    public int getIdNilai() {
        return idNilai;
    }

    public void setIdNilai(int idNilai) {
        this.idNilai = idNilai;
    }

    public int getIdKst() {
        return idKst;
    }

    public void setIdKst(int idKst) {
        this.idKst = idKst;
    }

    public BigDecimal getNilaiTugas() {
        return nilaiTugas;
    }

    public void setNilaiTugas(BigDecimal nilaiTugas) {
        this.nilaiTugas = nilaiTugas;
    }

    public BigDecimal getNilaiUts() {
        return nilaiUts;
    }

    public void setNilaiUts(BigDecimal nilaiUts) {
        this.nilaiUts = nilaiUts;
    }

    public BigDecimal getNilaiUas() {
        return nilaiUas;
    }

    public void setNilaiUas(BigDecimal nilaiUas) {
        this.nilaiUas = nilaiUas;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public String getNamaMahasiswa() {
        return namaMahasiswa;
    }

    public void setNamaMahasiswa(String namaMahasiswa) {
        this.namaMahasiswa = namaMahasiswa;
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
}