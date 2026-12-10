package viewmodel;

import dao.PeriodeDAO;
import model.Periode;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PeriodeViewModel {

    public static final String[] SEMESTER = {"GANJIL", "GENAP", "ANTARA"};

    private static final Pattern TAHUN_AJARAN =
        Pattern.compile("(\\d{4})/(\\d{4})");

    private final PeriodeDAO periodeDAO;

    // State daftar periode
    private List<Periode> periodeList = new ArrayList<>();

    private final PropertyChangeSupport changes =
            new PropertyChangeSupport(this);

    public PeriodeViewModel(PeriodeDAO periodeDAO) {
        this.periodeDAO = periodeDAO;
    }

    public List<Periode> getPeriodeList() {
        return new ArrayList<>(periodeList);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void loadPeriode() throws SQLException {
        periodeList = periodeDAO.findAll();

        changes.firePropertyChange(
            "periodeList", null, getPeriodeList()
        );
    }

    // Tanggal diisi dengan format yyyy-MM-dd
    public void addPeriode(
            String tahunAjaran,
            String semester,
            String tglMulai,
            String tglSelesai,
            boolean aktif) throws SQLException {

        Periode periode = siapkan(
            0, tahunAjaran, semester, tglMulai, tglSelesai, aktif
        );

        periodeDAO.insert(periode);

        loadPeriode();
    }

    public void updatePeriode(
            int idPeriode,
            String tahunAjaran,
            String semester,
            String tglMulai,
            String tglSelesai,
            boolean aktif) throws SQLException {

        Periode periode = siapkan(
            idPeriode, tahunAjaran, semester, tglMulai, tglSelesai, aktif
        );

        int rows = periodeDAO.update(periode);

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Periode tidak ditemukan."
            );
        }

        loadPeriode();
    }

    public void deletePeriode(int idPeriode)
            throws SQLException {
        int rows = periodeDAO.delete(idPeriode);

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Periode tidak ditemukan."
            );
        }

        loadPeriode();
    }

    // Memvalidasi isian lalu membuat objek Periode.
    private Periode siapkan(
            int idPeriode,
            String tahunAjaran,
            String semester,
            String tglMulai,
            String tglSelesai,
            boolean aktif) {

        String tahun = tahunAjaran == null ? "" : tahunAjaran.trim();
        Matcher matcher = TAHUN_AJARAN.matcher(tahun);

        if (!matcher.matches()
                || Integer.parseInt(matcher.group(2))
                    != Integer.parseInt(matcher.group(1)) + 1) {
            throw new IllegalArgumentException(
                "Tahun ajaran harus berformat yyyy/yyyy berurutan, contoh 2026/2027."
            );
        }

        if (!List.of(SEMESTER).contains(semester)) {
            throw new IllegalArgumentException(
                "Semester harus GANJIL, GENAP, atau ANTARA."
            );
        }

        LocalDate mulai;
        LocalDate selesai;

        try {
            mulai = LocalDate.parse(tglMulai == null ? "" : tglMulai.trim());
            selesai = LocalDate.parse(tglSelesai == null ? "" : tglSelesai.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                "Tanggal harus berformat yyyy-MM-dd, contoh 2026-08-24."
            );
        }

        if (selesai.isBefore(mulai)) {
            throw new IllegalArgumentException(
                "Tanggal selesai tidak boleh sebelum tanggal mulai."
            );
        }

        return new Periode(
            idPeriode, tahun, semester, mulai, selesai, aktif
        );
    }
}