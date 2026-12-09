package viewmodel;

import dao.JadwalDAO;
import dao.MataKuliahDAO;
import dao.PeriodeDAO;
import dao.RuanganDAO;
import model.Jadwal;
import model.MataKuliah;
import model.Periode;
import model.Ruangan;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class JadwalViewModel {

    public static final String[] HARI =
        {"SENIN", "SELASA", "RABU", "KAMIS", "JUMAT", "SABTU"};

    private final JadwalDAO jadwalDAO;
    private final MataKuliahDAO mataKuliahDAO;
    private final PeriodeDAO periodeDAO;
    private final RuanganDAO ruanganDAO;

    // State daftar jadwal
    private List<Jadwal> jadwalList = new ArrayList<>();

    private final PropertyChangeSupport changes =
            new PropertyChangeSupport(this);

    public JadwalViewModel(
            JadwalDAO jadwalDAO,
            MataKuliahDAO mataKuliahDAO,
            PeriodeDAO periodeDAO,
            RuanganDAO ruanganDAO) {

        this.jadwalDAO = jadwalDAO;
        this.mataKuliahDAO = mataKuliahDAO;
        this.periodeDAO = periodeDAO;
        this.ruanganDAO = ruanganDAO;
    }

    public List<Jadwal> getJadwalList() {
        return new ArrayList<>(jadwalList);
    }

    // Pilihan untuk ComboBox
    public List<MataKuliah> getMataKuliahList() throws SQLException {
        return mataKuliahDAO.findAll();
    }

    public List<Jadwal.Pilihan> getDosenList() throws SQLException {
        return jadwalDAO.findDosen();
    }

    public List<Periode> getPeriodeList() throws SQLException {
        return periodeDAO.findAll();
    }

    public List<Ruangan> getRuanganList() throws SQLException {
        return ruanganDAO.findAll();
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void loadJadwal() throws SQLException {
        jadwalList = jadwalDAO.findAll();

        changes.firePropertyChange(
            "jadwalList", null, getJadwalList()
        );
    }

    public void addJadwal(
            MataKuliah mataKuliah,
            Jadwal.Pilihan dosen,
            Periode periode,
            Ruangan ruangan,
            String kelas,
            String hari,
            String jamMulai,
            String jamSelesai,
            int kuota) throws SQLException {

        Jadwal jadwal = siapkan(
            0, mataKuliah, dosen, periode, ruangan,
            kelas, hari, jamMulai, jamSelesai, kuota
        );

        jadwalDAO.insert(jadwal);

        loadJadwal();
    }

    public void updateJadwal(
            int idJadwal,
            MataKuliah mataKuliah,
            Jadwal.Pilihan dosen,
            Periode periode,
            Ruangan ruangan,
            String kelas,
            String hari,
            String jamMulai,
            String jamSelesai,
            int kuota) throws SQLException {

        Jadwal jadwal = siapkan(
            idJadwal, mataKuliah, dosen, periode, ruangan,
            kelas, hari, jamMulai, jamSelesai, kuota
        );

        int rows = jadwalDAO.update(jadwal);

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Jadwal tidak ditemukan."
            );
        }

        loadJadwal();
    }

    public void deleteJadwal(int idJadwal)
            throws SQLException {
        int rows = jadwalDAO.delete(idJadwal);

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Jadwal tidak ditemukan."
            );
        }

        loadJadwal();
    }

    // Memvalidasi isian, memeriksa bentrok, lalu membuat objek Jadwal.
    private Jadwal siapkan(
            int idJadwal,
            MataKuliah mataKuliah,
            Jadwal.Pilihan dosen,
            Periode periode,
            Ruangan ruangan,
            String kelas,
            String hari,
            String jamMulai,
            String jamSelesai,
            int kuota) throws SQLException {

        if (mataKuliah == null || dosen == null
                || periode == null || ruangan == null) {
            throw new IllegalArgumentException(
                "Periode, mata kuliah, dosen, dan ruangan wajib dipilih."
            );
        }

        if (kelas == null || kelas.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Kelas wajib diisi."
            );
        }

        if (kelas.trim().length() > 5) {
            throw new IllegalArgumentException(
                "Kelas maksimal 5 karakter."
            );
        }

        if (!List.of(HARI).contains(hari)) {
            throw new IllegalArgumentException(
                "Hari tidak valid."
            );
        }

        if (kuota < 1) {
            throw new IllegalArgumentException(
                "Kuota minimal 1."
            );
        }

        LocalTime mulai;
        LocalTime selesai;

        try {
            mulai = LocalTime.parse(jamMulai == null ? "" : jamMulai.trim());
            selesai = LocalTime.parse(jamSelesai == null ? "" : jamSelesai.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                "Jam harus berformat HH:mm, contoh 08:00."
            );
        }

        if (!selesai.isAfter(mulai)) {
            throw new IllegalArgumentException(
                "Jam selesai harus lebih besar dari jam mulai."
            );
        }

        String bentrok = jadwalDAO.cariBentrok(
            periode.getIdPeriode(),
            ruangan.getIdRuangan(),
            dosen.getId(),
            hari,
            mulai,
            selesai,
            idJadwal
        );

        if (bentrok != null) {
            throw new IllegalArgumentException(bentrok);
        }

        return new Jadwal(
            idJadwal,
            mataKuliah.getIdMk(),
            dosen.getId(),
            periode.getIdPeriode(),
            ruangan.getIdRuangan(),
            kelas.trim(),
            hari,
            mulai,
            selesai,
            kuota
        );
    }
}