package viewmodel;

import dao.RuanganDAO;
import model.Ruangan;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RuanganViewModel {

    private final RuanganDAO dao;
    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);
    private List<Ruangan> ruanganList = new ArrayList<>();

    
    public RuanganViewModel(RuanganDAO dao) {
        this.dao = dao;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }

    public List<Ruangan> getRuanganList() {
        return Collections.unmodifiableList(ruanganList);
    }

    public void loadRuangan() throws SQLException {
        List<Ruangan> oldList = this.ruanganList;
        this.ruanganList = dao.findAll();
        pcs.firePropertyChange("ruanganList", oldList, this.ruanganList);
    }

    public void addRuangan(String kode, String gedung, String kapasitasStr) throws SQLException {
        int kapasitas = validasi(kode, gedung, kapasitasStr);

        Ruangan r = new Ruangan();
        r.setKodeRuangan(kode.trim().toUpperCase());
        r.setGedung(gedung.trim());
        r.setKapasitas(kapasitas);

        dao.insert(r);
        loadRuangan();
    }

    public void updateRuangan(int idRuangan, String kode, String gedung, String kapasitasStr) throws SQLException {
        if (idRuangan <= 0) {
            throw new IllegalArgumentException("ID ruangan tidak valid.");
        }
        int kapasitas = validasi(kode, gedung, kapasitasStr);

        Ruangan r = new Ruangan(
                idRuangan,
                kode.trim().toUpperCase(),
                gedung.trim(),
                kapasitas
        );

        dao.update(r);
        loadRuangan();
    }

    public void deleteRuangan(int idRuangan) throws SQLException {
        if (idRuangan <= 0) {
            throw new IllegalArgumentException("ID ruangan tidak valid.");
        }
        dao.delete(idRuangan);
        loadRuangan();
    }

    private int validasi(String kode, String gedung, String kapasitasStr) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode ruangan wajib diisi.");
        }
        if (gedung == null || gedung.isBlank()) {
            throw new IllegalArgumentException("Gedung wajib diisi.");
        }
        if (kapasitasStr == null || kapasitasStr.isBlank()) {
            throw new IllegalArgumentException("Kapasitas wajib diisi.");
        }
        try {
            int kapasitas = Integer.parseInt(kapasitasStr.trim());
            if (kapasitas <= 0) {
                throw new IllegalArgumentException("Kapasitas harus lebih dari 0.");
            }
            return kapasitas;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kapasitas harus berupa angka.");
        }
    }
}
