package viewmodel;

import dao.DosenDAO;
import dao.ProdiDAO;
import model.Dosen;
import model.Prodi;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class DosenViewModel {

    private static final Pattern EMAIL =
        Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final DosenDAO dosenDAO;
    private final ProdiDAO prodiDAO;

    // State daftar dosen
    private List<Dosen> dosenList = new ArrayList<>();

    private final PropertyChangeSupport changes =
            new PropertyChangeSupport(this);

    public DosenViewModel(
            DosenDAO dosenDAO,
            ProdiDAO prodiDAO) {

        this.dosenDAO = dosenDAO;
        this.prodiDAO = prodiDAO;
    }

    public List<Dosen> getDosenList() {
        return new ArrayList<>(dosenList);
    }

    // Pilihan prodi untuk ComboBox
    public List<Prodi> getProdiList() throws SQLException {
        return prodiDAO.findAll();
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void loadDosen() throws SQLException {
        dosenList = dosenDAO.findAll();

        changes.firePropertyChange(
            "dosenList", null, getDosenList()
        );
    }

    public void addDosen(
            Prodi prodi,
            String nidn,
            String nama,
            String email) throws SQLException {

        validasi(prodi, nidn, nama, email);

        Dosen dosen = new Dosen(
            0,
            prodi.getIdProdi(),
            nidn.trim(),
            nama.trim(),
            emailAtauNull(email)
        );

        dosenDAO.insert(dosen);

        loadDosen();
    }

    public void updateDosen(
            int idDosen,
            Prodi prodi,
            String nidn,
            String nama,
            String email) throws SQLException {

        validasi(prodi, nidn, nama, email);

        int rows = dosenDAO.update(
            idDosen,
            prodi.getIdProdi(),
            nidn.trim(),
            nama.trim(),
            emailAtauNull(email)
        );

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Dosen tidak ditemukan."
            );
        }

        loadDosen();
    }

    public void deleteDosen(int idDosen)
            throws SQLException {
        int rows = dosenDAO.delete(idDosen);

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Dosen tidak ditemukan."
            );
        }

        loadDosen();
    }

    // Email kosong disimpan sebagai NULL di database.
    private String emailAtauNull(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        return email.trim();
    }

    private void validasi(
            Prodi prodi,
            String nidn,
            String nama,
            String email) {

        if (prodi == null) {
            throw new IllegalArgumentException(
                "Pilih program studi terlebih dahulu."
            );
        }

        if (nidn == null || nidn.trim().isEmpty()
                || nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "NIDN dan Nama Dosen wajib diisi."
            );
        }

        if (nidn.trim().length() > 20) {
            throw new IllegalArgumentException(
                "NIDN maksimal 20 karakter."
            );
        }

        if (nama.trim().length() > 100) {
            throw new IllegalArgumentException(
                "Nama Dosen maksimal 100 karakter."
            );
        }

        String emailBersih = emailAtauNull(email);

        if (emailBersih != null) {
            if (emailBersih.length() > 100) {
                throw new IllegalArgumentException(
                    "Email maksimal 100 karakter."
                );
            }

            if (!EMAIL.matcher(emailBersih).matches()) {
                throw new IllegalArgumentException(
                    "Format email tidak valid."
                );
            }
        }
    }
}