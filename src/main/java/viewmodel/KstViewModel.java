
package viewmodel;

import dao.KstDAO;
import model.Kst; 

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KstViewModel {

    public static final int MAKS_SKS = 24;

    private final KstDAO kstDAO = new KstDAO();

    private final int idMahasiswa;
    private final int idPeriode;

    private List<Kst> daftarKst = new ArrayList<>();
    private Kst kstTerpilih;
    private int totalSks = 0;
    private String pesan = "";

    public KstViewModel(int idMahasiswa, int idPeriode) {
        this.idMahasiswa = idMahasiswa;
        this.idPeriode = idPeriode;
    }

    // Memuat daftar KST mahasiswa
    public void load() {
        try {
            daftarKst = new ArrayList<>(
                    kstDAO.findByMahasiswaAndPeriode(
                            idMahasiswa, idPeriode
                    )
            );

            totalSks = kstDAO.totalSks(
                    idMahasiswa, idPeriode
            );

        } catch (SQLException e) {
            pesan = "Gagal memuat KST: " + e.getMessage();
        }
    }

    // Mengambil mata kuliah
    public boolean ambilMataKuliah(
            int idJadwal, int sksMk, int kuota) {

        if (idMahasiswa <= 0 || idJadwal <= 0) {
            pesan = "Data mahasiswa atau jadwal tidak valid.";
            return false;
        }

        if (sksMk <= 0) {
            pesan = "Jumlah SKS tidak valid.";
            return false;
        }

        if (kuota <= 0) {
            pesan = "Kuota kelas tidak valid.";
            return false;
        }

        try {
            if (kstDAO.exists(idMahasiswa, idJadwal)) {
                pesan = "Mata kuliah ini sudah ada di KST.";
                return false;
            }

            if (totalSks + sksMk > MAKS_SKS) {
                pesan = "Total SKS melebihi batas "
                        + MAKS_SKS + ".";
                return false;
            }

            if (kstDAO.countByJadwal(idJadwal) >= kuota) {
                pesan = "Kuota kelas sudah penuh.";
                return false;
            }

            kstDAO.insert(new Kst(idMahasiswa, idJadwal));

            load();

            pesan = "Mata kuliah berhasil diambil.";
            return true;

        } catch (SQLException e) {
            pesan = "Gagal mengambil mata kuliah: "
                    + e.getMessage();
            return false;
        }
    }

    // Memilih mata kuliah
    public void pilihKst(Kst kst) {
        this.kstTerpilih = kst;
    }

    // Membatalkan mata kuliah
    public boolean batalAmbil() {

        if (kstTerpilih == null) {
            pesan = "Pilih mata kuliah terlebih dahulu.";
            return false;
        }

        try {
            kstDAO.delete(kstTerpilih.getIdKst());

            kstTerpilih = null;

            load();

            pesan = "Mata kuliah berhasil dibatalkan.";
            return true;

        } catch (SQLException e) {
            pesan = "Tidak dapat membatalkan mata kuliah: "
                    + e.getMessage();
            return false;
        }
    }

    // Getter dan Setter
    public List<Kst> getDaftarKst() {
        return daftarKst;
    }

    public Kst getKstTerpilih() {
        return kstTerpilih;
    }

    public void setKstTerpilih(Kst kstTerpilih) {
        this.kstTerpilih = kstTerpilih;
    }

    public int getTotalSks() {
        return totalSks;
    }

    public String getPesan() {
        return pesan;
    }
}
