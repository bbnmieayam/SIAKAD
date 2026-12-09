package viewmodel;

import dao.FakultasDAO;
import dao.ProdiDAO;
import model.Fakultas;
import model.Prodi;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdiViewModel {

    public static final String[] JENJANG = {"D3", "S1", "S2"};

    private final ProdiDAO prodiDAO;
    private final FakultasDAO fakultasDAO;

    // State daftar prodi
    private List<Prodi> prodiList = new ArrayList<>();

    private final PropertyChangeSupport changes =
            new PropertyChangeSupport(this);

    public ProdiViewModel(
            ProdiDAO prodiDAO,
            FakultasDAO fakultasDAO) {

        this.prodiDAO = prodiDAO;
        this.fakultasDAO = fakultasDAO;
    }

    public List<Prodi> getProdiList() {
        return new ArrayList<>(prodiList);
    }

    // Pilihan fakultas untuk ComboBox
    public List<Fakultas> getFakultasList() throws SQLException {
        return fakultasDAO.findAll();
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void loadProdi() throws SQLException {
        prodiList = prodiDAO.findAll();

        changes.firePropertyChange(
            "prodiList", null, getProdiList()
        );
    }

    public void addProdi(
            Fakultas fakultas,
            String kodeProdi,
            String namaProdi,
            String jenjang) throws SQLException {

        validasi(fakultas, kodeProdi, namaProdi, jenjang);

        Prodi prodi = new Prodi(
            0,
            fakultas.getIdFakultas(),
            kodeProdi.trim(),
            namaProdi.trim(),
            jenjang
        );

        prodiDAO.insert(prodi);

        loadProdi();
    }

    public void updateProdi(
            int idProdi,
            Fakultas fakultas,
            String kodeProdi,
            String namaProdi,
            String jenjang) throws SQLException {

        validasi(fakultas, kodeProdi, namaProdi, jenjang);

        int rows = prodiDAO.update(
            idProdi,
            fakultas.getIdFakultas(),
            kodeProdi.trim(),
            namaProdi.trim(),
            jenjang
        );

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Prodi tidak ditemukan."
            );
        }

        loadProdi();
    }

    public void deleteProdi(int idProdi)
            throws SQLException {
        int rows = prodiDAO.delete(idProdi);

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Prodi tidak ditemukan."
            );
        }

        loadProdi();
    }

    private void validasi(
            Fakultas fakultas,
            String kodeProdi,
            String namaProdi,
            String jenjang) {

        if (fakultas == null) {
            throw new IllegalArgumentException(
                "Pilih fakultas terlebih dahulu."
            );
        }

        if (kodeProdi == null || kodeProdi.trim().isEmpty()
                || namaProdi == null || namaProdi.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Kode Prodi dan Nama Prodi wajib diisi."
            );
        }

        if (kodeProdi.trim().length() > 10) {
            throw new IllegalArgumentException(
                "Kode Prodi maksimal 10 karakter."
            );
        }

        if (namaProdi.trim().length() > 100) {
            throw new IllegalArgumentException(
                "Nama Prodi maksimal 100 karakter."
            );
        }

        if (!List.of(JENJANG).contains(jenjang)) {
            throw new IllegalArgumentException(
                "Jenjang harus D3, S1, atau S2."
            );
        }
    }
}