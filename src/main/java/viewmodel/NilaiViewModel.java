package viewmodel;

import dao.JadwalDAO;
import dao.NilaiDAO;
import dao.PeriodeDAO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Jadwal;
import model.Nilai;
import model.Periode;

public class NilaiViewModel {
    private final NilaiDAO nilaiDAO = new NilaiDAO();
    private final JadwalDAO jadwalDAO = new JadwalDAO();
    private final PeriodeDAO periodeDAO = new PeriodeDAO();


    // semua periode kuliah (isi ComboBox "Periode")
    public List<Periode> getPeriodeList() throws SQLException {
        return periodeDAO.findAll();
    }

    // semua jadwal pada satu periode, dari semua dosen (isi ComboBox "Jadwal kelas")
    public List<Jadwal> getJadwalByPeriode(int idPeriode) throws SQLException {
        List<Jadwal> hasil = new ArrayList<>();
        for (Jadwal jadwal : jadwalDAO.findAll()) {
            if (jadwal.getIdPeriode() == idPeriode) {
                hasil.add(jadwal);
            }
        }
        return hasil;
    }

    // daftar mahasiswa beserta nilainya dalam satu jadwal (isi tabel admin)
    public List<Nilai> getNilaiByJadwal(int idJadwal) throws SQLException {
        return nilaiDAO.getByJadwal(idJadwal);
    }

    // kolom boleh dikosongkan (disimpan NULL), tapi kalau diisi harus angka 0 - 100
    public void simpan(int idKst, String tugas, String uts, String uas) throws SQLException {
        if (idKst <= 0) {
            throw new IllegalArgumentException("Pilih mahasiswa pada tabel terlebih dahulu");
        }
        BigDecimal nilaiTugas = ubahKeAngka(tugas, "Tugas");
        BigDecimal nilaiUts = ubahKeAngka(uts, "UTS");
        BigDecimal nilaiUas = ubahKeAngka(uas, "UAS");
        nilaiDAO.simpan(new Nilai(idKst, nilaiTugas, nilaiUts, nilaiUas));
    }


    // semua nilai milik satu mahasiswa, semua semester (isi tabel mahasiswa)
    public List<Nilai> getNilaiMahasiswa(int idMahasiswa) throws SQLException {
        return nilaiDAO.getByMahasiswa(idMahasiswa);
    }

    // IPK = jumlah (bobot huruf x SKS) / jumlah SKS
    // mata kuliah yang nilainya belum lengkap tidak ikut dihitung
    // hasilnya null kalau belum ada satu pun nilai lengkap
    public BigDecimal hitungIpk(List<Nilai> daftarNilai) {
        int totalMutu = 0;
        int totalSks = 0;
        for (Nilai nilai : daftarNilai) {
            Integer bobot = nilai.getBobot();
            if (bobot != null) {
                totalMutu += bobot * nilai.getSks();
                totalSks += nilai.getSks();
            }
        }
        if (totalSks == 0) {
            return null;
        }
        return BigDecimal.valueOf(totalMutu)
                .divide(BigDecimal.valueOf(totalSks), 2, RoundingMode.HALF_UP);
    }

    // total SKS yang ikut dihitung di IPK
    public int hitungTotalSks(List<Nilai> daftarNilai) {
        int total = 0;
        for (Nilai nilai : daftarNilai) {
            if (nilai.getBobot() != null) {
                total += nilai.getSks();
            }
        }
        return total;
    }



    // satu baris tabel admin: NIM, Nama, Tugas, UTS, UAS, Akhir, Huruf
    public Object[] barisAdmin(Nilai nilai) {
        return new Object[]{
            nilai.getNim(),
            nilai.getNamaMahasiswa(),
            formatNilai(nilai.getNilaiTugas()),
            formatNilai(nilai.getNilaiUts()),
            formatNilai(nilai.getNilaiUas()),
            formatDuaDesimal(nilai.getNilaiAkhir()),
            nilai.getHuruf()
        };
    }

    // satu baris tabel mahasiswa: Mata Kuliah, Tugas, UTS, UAS, Akhir, Huruf
    public Object[] barisMahasiswa(Nilai nilai) {
        return new Object[]{
            nilai.getNamaMk(),
            formatNilai(nilai.getNilaiTugas()),
            formatNilai(nilai.getNilaiUts()),
            formatNilai(nilai.getNilaiUas()),
            formatDuaDesimal(nilai.getNilaiAkhir()),
            nilai.getHuruf()
        };
    }

    // teks di ComboBox: "IF201 - Basis Data (A) - SENIN 08:00"
    public String labelJadwal(Jadwal jadwal) {
        return jadwal.getKodeMk() + " - " + jadwal.getNamaMk() + " (" + jadwal.getKelas() + ") - "
                + jadwal.getHari() + " " + jadwal.getJamMulai();
    }

    // teks di ComboBox admin: "IF201 - Basis Data (A) - SENIN 08:00 - Dr. Andi Wijaya"
    public String labelJadwalAdmin(Jadwal jadwal) {
        return labelJadwal(jadwal) + " - " + jadwal.getNamaDosen();
    }

    // teks di ComboBox periode: "2026/2027 GANJIL (aktif)"
    public String labelPeriode(Periode periode) {
        return periode.toString() + (periode.isAktif() ? " (aktif)" : "");
    }

    // ringkasan kelas: "Peserta: 4 · Sudah lengkap: 2 · Rata-rata akhir: 88.45"
    // rata-rata hanya dari mahasiswa yang nilai akhirnya sudah ada
    public String ringkasan(List<Nilai> daftarNilai) {
        int lengkap = 0;
        BigDecimal jumlah = BigDecimal.ZERO;
        for (Nilai nilai : daftarNilai) {
            BigDecimal akhir = nilai.getNilaiAkhir();
            if (akhir != null) {
                lengkap++;
                jumlah = jumlah.add(akhir);
            }
        }
        String rataRata = lengkap == 0
                ? "-"
                : jumlah.divide(BigDecimal.valueOf(lengkap), 2, RoundingMode.HALF_UP).toPlainString();
        return "Peserta: " + daftarNilai.size() + " \u00b7 Sudah lengkap: " + lengkap
                + " \u00b7 Rata-rata akhir: " + rataRata;
    }

    // untuk sel tabel: 85 atau 85.5, "-" kalau kosong
    public String formatNilai(BigDecimal angka) {
        if (angka == null) {
            return "-";
        }
        return angka.stripTrailingZeros().toPlainString();
    }

    // untuk isi JTextField: kosong kalau belum ada nilai
    public String formatIsian(BigDecimal angka) {
        if (angka == null) {
            return "";
        }
        return angka.stripTrailingZeros().toPlainString();
    }

    // untuk nilai akhir dan IPK: 84.90, "-" kalau kosong
    public String formatDuaDesimal(BigDecimal angka) {
        if (angka == null) {
            return "-";
        }
        return angka.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    // ubah teks dari JTextField menjadi angka; koma desimal ("85,5") diterima
    private BigDecimal ubahKeAngka(String teks, String namaKolom) {
        if (teks == null || teks.isBlank()) {
            return null;
        }
        BigDecimal angka;
        try {
            angka = new BigDecimal(teks.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Nilai " + namaKolom + " harus berupa angka");
        }
        if (angka.compareTo(BigDecimal.ZERO) < 0 || angka.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("Nilai " + namaKolom + " harus antara 0 sampai 100");
        }
        return angka.setScale(2, RoundingMode.HALF_UP);
    }
}