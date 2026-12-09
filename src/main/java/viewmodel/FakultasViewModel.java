package viewmodel;

import dao.FakultasDAO;
import model.Fakultas;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FakultasViewModel {

    private final FakultasDAO fakultasDAO;

    // State daftar fakultas
    private List<Fakultas> fakultasList = new ArrayList<>();

    private final PropertyChangeSupport changes =
            new PropertyChangeSupport(this);

    public FakultasViewModel(FakultasDAO fakultasDAO) {
        this.fakultasDAO = fakultasDAO;
    }

    public List<Fakultas> getFakultasList() {
        return new ArrayList<>(fakultasList);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void loadFakultas() throws SQLException {
        fakultasList = fakultasDAO.findAll();

        changes.firePropertyChange(
            "fakultasList", null, getFakultasList()
        );
    }

    public void addFakultas(
            String kodeFakultas,
            String namaFakultas) throws SQLException {

        validasi(kodeFakultas, namaFakultas);

        Fakultas fakultas = new Fakultas(
            0,
            kodeFakultas.trim(),
            namaFakultas.trim()
        );

        fakultasDAO.insert(fakultas);

        loadFakultas();
    }

    public void updateFakultas(
            int idFakultas,
            String kodeFakultas,
            String namaFakultas) throws SQLException {

        validasi(kodeFakultas, namaFakultas);

        int rows = fakultasDAO.update(
            idFakultas,
            kodeFakultas.trim(),
            namaFakultas.trim()
        );

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Fakultas tidak ditemukan."
            );
        }

        loadFakultas();
    }

    public void deleteFakultas(int idFakultas)
            throws SQLException {
        int rows = fakultasDAO.delete(idFakultas);

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Fakultas tidak ditemukan."
            );
        }

        loadFakultas();
    }

    private void validasi(
            String kodeFakultas,
            String namaFakultas) {

        if (kodeFakultas == null || kodeFakultas.trim().isEmpty()
                || namaFakultas == null || namaFakultas.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Kode Fakultas dan Nama Fakultas wajib diisi."
            );
        }

        if (kodeFakultas.trim().length() > 10) {
            throw new IllegalArgumentException(
                "Kode Fakultas maksimal 10 karakter."
            );
        }

        if (namaFakultas.trim().length() > 100) {
            throw new IllegalArgumentException(
                "Nama Fakultas maksimal 100 karakter."
            );
        }
    }
}