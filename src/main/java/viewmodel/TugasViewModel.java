
package viewmodel;

import dao.PengumpulanTugasDAO;
import dao.TugasDAO;
import model.PengumpulanTugas;
import model.Tugas;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TugasViewModel {

    private final TugasDAO tugasDAO = new TugasDAO();
    private final PengumpulanTugasDAO pengumpulanDAO =
            new PengumpulanTugasDAO();

    private List<Tugas> daftarTugas = new ArrayList<>();
    private List<PengumpulanTugas> daftarPengumpulan =
            new ArrayList<>();

    private Tugas tugasTerpilih;

    // Form input
    private String judul = "";
    private String deskripsi = "";
    private LocalDateTime batasKumpul;

    private String pesan = "";

    public TugasViewModel() {
    }

    // ================= DOSEN =================

    // Memuat tugas berdasarkan jadwal
    public void loadByJadwal(int idJadwal) {
        try {
            daftarTugas = new ArrayList<>(
                    tugasDAO.findByJadwal(idJadwal)
            );

            pesan = "";

        } catch (SQLException e) {
            pesan = "Gagal memuat tugas: " + e.getMessage();
        }
    }

    // Menyimpan atau memperbarui tugas
    public boolean simpan(int idJadwal) {

        if (idJadwal <= 0) {
            pesan = "Jadwal tidak valid.";
            return false;
        }

        if (judul == null || judul.isBlank()) {
            pesan = "Judul tugas wajib diisi.";
            return false;
        }

        if (batasKumpul == null) {
            pesan = "Batas pengumpulan wajib diisi.";
            return false;
        }

        if (batasKumpul.isBefore(LocalDateTime.now())) {
            pesan = "Batas pengumpulan tidak boleh di masa lalu.";
            return false;
        }

        try {
            if (tugasTerpilih == null) {

                Tugas tugasBaru = new Tugas(
                        idJadwal,
                        judul.trim(),
                        deskripsi,
                        batasKumpul
                );

                int id = tugasDAO.insert(tugasBaru);

                if (id <= 0) {
                    pesan = "Tugas gagal dibuat.";
                    return false;
                }

                tugasTerpilih = null;
                kosongkanForm();
                loadByJadwal(idJadwal);

                pesan = "Tugas berhasil dibuat.";

            } else {

                tugasTerpilih.setJudul(judul.trim());
                tugasTerpilih.setDeskripsi(deskripsi);
                tugasTerpilih.setBatasKumpul(batasKumpul);

                if (!tugasDAO.update(tugasTerpilih)) {
                    pesan = "Tugas tidak ditemukan atau gagal diperbarui.";
                    return false;
                }

                tugasTerpilih = null;
                kosongkanForm();
                loadByJadwal(idJadwal);

                pesan = "Tugas berhasil diperbarui.";
            }

            return true;

        } catch (SQLException e) {
            pesan = "Gagal menyimpan tugas: " + e.getMessage();
            return false;
        }
    }

    // Memilih tugas
    public void pilihTugas(Tugas tugas) {
        tugasTerpilih = tugas;

        if (tugas == null) {
            kosongkanForm();
            return;
        }

        judul = tugas.getJudul();
        deskripsi = tugas.getDeskripsi();
        batasKumpul = tugas.getBatasKumpul();
    }

    // Menghapus tugas
    public boolean hapus(int idJadwal) {

        if (tugasTerpilih == null) {
            pesan = "Pilih tugas terlebih dahulu.";
            return false;
        }

        try {
            boolean berhasil = tugasDAO.delete(
                    tugasTerpilih.getIdTugas()
            );

            if (!berhasil) {
                pesan = "Tugas gagal dihapus.";
                return false;
            }

            tugasTerpilih = null;
            kosongkanForm();

            loadByJadwal(idJadwal);

            pesan = "Tugas berhasil dihapus.";
            return true;

        } catch (SQLException e) {
            pesan = "Gagal menghapus tugas: " + e.getMessage();
            return false;
        }
    }

    // Memuat data pengumpulan tugas
    public void loadPengumpulan(int idTugas) {
        try {
            daftarPengumpulan = new ArrayList<>(
                    pengumpulanDAO.findByTugas(idTugas)
            );

            pesan = "";

        } catch (SQLException e) {
            pesan = "Gagal memuat pengumpulan: " + e.getMessage();
        }
    }

    // ================= MAHASISWA =================

    // Memuat tugas berdasarkan mahasiswa
    public void loadByMahasiswa(int idMahasiswa) {
        try {
            daftarTugas = new ArrayList<>(
                    tugasDAO.findByMahasiswa(idMahasiswa)
            );

            pesan = "";

        } catch (SQLException e) {
            pesan = "Gagal memuat tugas: " + e.getMessage();
        }
    }

    // Mengumpulkan tugas
    public boolean kumpulkan(Tugas tugas, int idKst) {

        if (tugas == null) {
            pesan = "Pilih tugas terlebih dahulu.";
            return false;
        }

        if (idKst <= 0) {
            pesan = "Data KST tidak valid.";
            return false;
        }

        try {
            if (tugas.isTerlambat()) {
                pesan = "Batas pengumpulan sudah lewat.";
                return false;
            }

            if (pengumpulanDAO.exists(
                    tugas.getIdTugas(), idKst)) {

                pesan = "Tugas ini sudah dikumpulkan.";
                return false;
            }

            int id = pengumpulanDAO.insert(
                    new PengumpulanTugas(
                            tugas.getIdTugas(), idKst
                    )
            );

            if (id <= 0) {
                pesan = "Pengumpulan tugas gagal.";
                return false;
            }

            pesan = "Tugas berhasil dikumpulkan.";
            return true;

        } catch (SQLException e) {
            pesan = "Gagal mengumpulkan tugas: " + e.getMessage();
            return false;
        }
    }

    // ================= FORM =================

    // Mengosongkan form
    public void kosongkanForm() {
        judul = "";
        deskripsi = "";
        batasKumpul = null;
    }

    // ================= GETTER DAN SETTER =================

    public List<Tugas> getDaftarTugas() {
        return daftarTugas;
    }

    public List<PengumpulanTugas> getDaftarPengumpulan() {
        return daftarPengumpulan;
    }

    public Tugas getTugasTerpilih() {
        return tugasTerpilih;
    }

    public void setTugasTerpilih(Tugas tugasTerpilih) {
        pilihTugas(tugasTerpilih);
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public LocalDateTime getBatasKumpul() {
        return batasKumpul;
    }

    public void setBatasKumpul(LocalDateTime batasKumpul) {
        this.batasKumpul = batasKumpul;
    }

    public String getPesan() {
        return pesan;
    }
}
