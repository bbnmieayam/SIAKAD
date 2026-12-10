package viewmodel;

import dao.MataKuliahDAO;
import dao.ProdiDAO;
import model.MataKuliah;
import model.Prodi;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MataKuliahViewModel {

    public static final int SKS_MIN = 1;
    public static final int SKS_MAX = 6;

    private final MataKuliahDAO mataKuliahDAO;
    private final ProdiDAO prodiDAO;

    // State daftar mata kuliah
    private List<MataKuliah> mataKuliahList = new ArrayList<>();

    private final PropertyChangeSupport changes =
            new PropertyChangeSupport(this);

    public MataKuliahViewModel(
            MataKuliahDAO mataKuliahDAO,
            ProdiDAO prodiDAO) {

        this.mataKuliahDAO = mataKuliahDAO;
        this.prodiDAO = prodiDAO;
    }

    public List<MataKuliah> getMataKuliahList() {
        return new ArrayList<>(mataKuliahList);
    }

    // Pilihan prodi untuk ComboBox
    public List<Prodi> getProdiList() throws SQLException {
        return prodiDAO.findAll();
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void loadMataKuliah() throws SQLException {
        mataKuliahList = mataKuliahDAO.findAll();

        changes.firePropertyChange(
            "mataKuliahList", null, getMataKuliahList()
        );
    }

    public void addMataKuliah(
            Prodi prodi,
            String kodeMk,
            String namaMk,
            int sks) throws SQLException {

        validasi(prodi, kodeMk, namaMk, sks);

        MataKuliah mk = new MataKuliah(
            0,
            prodi.getIdProdi(),
            kodeMk.trim(),
            namaMk.trim(),
            sks
        );

        mataKuliahDAO.insert(mk);

        loadMataKuliah();
    }

    public void updateMataKuliah(
            int idMk,
            Prodi prodi,
            String kodeMk,
            String namaMk,
            int sks) throws SQLException {

        validasi(prodi, kodeMk, namaMk, sks);

        int rows = mataKuliahDAO.update(
            idMk,
            prodi.getIdProdi(),
            kodeMk.trim(),
            namaMk.trim(),
            sks
        );

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Mata kuliah tidak ditemukan."
            );
        }

        loadMataKuliah();
    }

    public void deleteMataKuliah(int idMk)
            throws SQLException {
        int rows = mataKuliahDAO.delete(idMk);

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Mata kuliah tidak ditemukan."
            );
        }

        loadMataKuliah();
    }

    private void validasi(
            Prodi prodi,
            String kodeMk,
            String namaMk,
            int sks) {

        if (prodi == null) {
            throw new IllegalArgumentException(
                "Pilih program studi terlebih dahulu."
            );
        }

        if (kodeMk == null || kodeMk.trim().isEmpty()
                || namaMk == null || namaMk.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Kode MK dan Nama MK wajib diisi."
            );
        }

        if (kodeMk.trim().length() > 10) {
            throw new IllegalArgumentException(
                "Kode MK maksimal 10 karakter."
            );
        }

        if (namaMk.trim().length() > 100) {
            throw new IllegalArgumentException(
                "Nama MK maksimal 100 karakter."
            );
        }

        if (sks < SKS_MIN || sks > SKS_MAX) {
            throw new IllegalArgumentException(
                "SKS harus antara " + SKS_MIN + " dan " + SKS_MAX + "."
            );
        }
    }
}