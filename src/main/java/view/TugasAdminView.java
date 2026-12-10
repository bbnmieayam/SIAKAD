/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.PengumpulanTugas;
import model.Tugas;
import viewmodel.TugasViewModel;
/**
 *
 * @author ASUS
 */
public class TugasAdminView extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TugasAdminView.class.getName());
    private final TugasViewModel viewModel = new TugasViewModel();
    private final List<PeriodeItem> listPeriode = new ArrayList<>();
    private final List<JadwalItem> listJadwal = new ArrayList<>();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private boolean isLoading = false;

    public TugasAdminView() {
        initComponents();
        setLocationRelativeTo(null);
        initDataAwal();
    }

    private void initDataAwal() {
        kosongkanTabelTugas();
        kosongkanTabelPengumpulan();

        isLoading = true;
        loadComboPeriode();
        isLoading = false;

        if (!listPeriode.isEmpty()) {
            loadComboJadwal(listPeriode.get(0).idPeriode);
            muatDataTugas();
        }

        // Listener klik baris pada tableTugas -> isi form edit & muat tabel pengumpulan
        tableTugas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tableTugas.getSelectedRow();
                if (row >= 0 && row < viewModel.getDaftarTugas().size()) {
                    Tugas t = viewModel.getDaftarTugas().get(row);
                    viewModel.pilihTugas(t);

                    textFieldJudul.setText(viewModel.getJudul());
                    jTextField1.setText(viewModel.getDeskripsi());
                    textFieldBatasKumpul.setText(
                            viewModel.getBatasKumpul() != null ? viewModel.getBatasKumpul().format(fmt) : ""
                    );

                    muatDataPengumpulan(t.getIdTugas());
                }
            }
        });
    }

    private void muatDataTugas() {
        int idxJadwal = comboBoxJadwal.getSelectedIndex();
        if (idxJadwal < 0 || listJadwal.isEmpty()) {
            kosongkanTabelTugas();
            kosongkanTabelPengumpulan();
            labelTugasDIkumpul.setText("-");
            return;
        }

        int idJadwal = listJadwal.get(idxJadwal).idJadwal;
        viewModel.loadByJadwal(idJadwal);

        if (!viewModel.getPesan().isEmpty()) {
            JOptionPane.showMessageDialog(this, viewModel.getPesan(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        refreshTabelTugas();
        resetFormInput();
    }

    private void refreshTabelTugas() {
        kosongkanTabelTugas();
        DefaultTableModel model = (DefaultTableModel) tableTugas.getModel();

        int no = 1;
        for (Tugas t : viewModel.getDaftarTugas()) {
            String dibuat = (t.getTglDibuat() != null) ? t.getTglDibuat().format(fmt) : "-";
            String batas = (t.getBatasKumpul() != null) ? t.getBatasKumpul().format(fmt) : "-";
            String status = t.isTerlambat() ? "Ditutup" : "Aktif";

            model.addRow(new Object[]{
                no++,
                t.getJudul(),
                t.getNamaMk(),
                dibuat,
                batas,
                status
            });
        }
    }

    private void muatDataPengumpulan(int idTugas) {
        viewModel.loadPengumpulan(idTugas);

        if (!viewModel.getPesan().isEmpty()) {
            JOptionPane.showMessageDialog(this, viewModel.getPesan(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        kosongkanTabelPengumpulan();
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();

        int no = 1;
        for (PengumpulanTugas p : viewModel.getDaftarPengumpulan()) {

            String waktu = (p.getWaktuKumpul() != null) ? p.getWaktuKumpul().format(fmt) : "-";
            model.addRow(new Object[]{
                no++,
                p.getNim(),
                p.getNamaMahasiswa(),
                waktu
            });
        }

        labelTugasDIkumpul.setText(viewModel.getDaftarPengumpulan().size() + " mhs");
    }

    private void resetFormInput() {
        tableTugas.clearSelection();
        viewModel.pilihTugas(null);
        textFieldJudul.setText("");
        jTextField1.setText("");
        textFieldBatasKumpul.setText("");
        kosongkanTabelPengumpulan();
        labelTugasDIkumpul.setText("-");
    }

    private void kosongkanTabelTugas() {
        ((DefaultTableModel) tableTugas.getModel()).setRowCount(0);
    }

    private void kosongkanTabelPengumpulan() {
        ((DefaultTableModel) jTable1.getModel()).setRowCount(0);
    }

    // --- QUERY COMBOBOX PERIODE & JADWAL ---

    private void loadComboPeriode() {
    listPeriode.clear();
    DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
    String sql = "SELECT * FROM periode ORDER BY id_periode DESC";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        java.sql.ResultSetMetaData meta = rs.getMetaData();

        while (rs.next()) {
            java.util.StringJoiner nama = new java.util.StringJoiner(" - ");
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                String kolom = meta.getColumnLabel(i).toLowerCase();
                String nilai = rs.getString(i);
                if (kolom.equals("id_periode") || kolom.contains("aktif")
                        || kolom.contains("status") || nilai == null) {
                    continue;
                }
                nama.add(nilai);
            }

            PeriodeItem p = new PeriodeItem(rs.getInt("id_periode"), nama.toString());
            listPeriode.add(p);
            model.addElement(p.namaPeriode);
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Gagal memuat Periode: " + e.getMessage());
    }
    comboBoxPeriode.setModel(model);
}

    private void loadComboJadwal(int idPeriode) {
        isLoading = true;
        listJadwal.clear();
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();

        String sql = "SELECT j.id_jadwal, j.kelas, mk.kode_mk, mk.nama_mk " +
                     "FROM jadwal j " +
                     "JOIN mata_kuliah mk ON j.id_mk = mk.id_mk " +
                     "WHERE j.id_periode = ? " +
                     "ORDER BY mk.kode_mk ASC, j.kelas ASC";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idPeriode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JadwalItem j = new JadwalItem(
                            rs.getInt("id_jadwal"),
                            rs.getString("kode_mk"),
                            rs.getString("nama_mk"),
                            rs.getString("kelas")
                    );
                    listJadwal.add(j);
                    model.addElement(j.toString());
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat Jadwal: " + e.getMessage());
        }

        comboBoxJadwal.setModel(model);
        isLoading = false;
    }

    private static class PeriodeItem {
        int idPeriode;
        String namaPeriode;
        PeriodeItem(int idPeriode, String namaPeriode) {
            this.idPeriode = idPeriode;
            this.namaPeriode = namaPeriode;
        }
    }

    private static class JadwalItem {
        int idJadwal;
        String kodeMk;
        String namaMk;
        String kelas;
        JadwalItem(int idJadwal, String kodeMk, String namaMk, String kelas) {
            this.idJadwal = idJadwal;
            this.kodeMk = kodeMk;
            this.namaMk = namaMk;
            this.kelas = kelas;
        }
        @Override
        public String toString() {
            return kodeMk + " - " + namaMk + " (" + kelas + ")";
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        labelKelolaTugas = new javax.swing.JLabel();
        labelPeriode = new javax.swing.JLabel();
        comboBoxPeriode = new javax.swing.JComboBox<>();
        labelJadwal = new javax.swing.JLabel();
        comboBoxJadwal = new javax.swing.JComboBox<>();
        labelDataTugas = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableTugas = new javax.swing.JTable();
        labelJudul = new javax.swing.JLabel();
        labelDeskripsi = new javax.swing.JLabel();
        labelBatasKumpul = new javax.swing.JLabel();
        textFieldJudul = new javax.swing.JTextField();
        jTextField1 = new javax.swing.JTextField();
        textFieldBatasKumpul = new javax.swing.JTextField();
        labelFormatWaktu = new javax.swing.JLabel();
        buttonBaru = new javax.swing.JButton();
        buttonSimpan = new javax.swing.JButton();
        buttonHapus = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        labelPengumpulan = new javax.swing.JLabel();
        labelTugasDIkumpul = new javax.swing.JLabel();
        buttonKembali = new javax.swing.JButton();
        btnKembali = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        labelKelolaTugas.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        labelKelolaTugas.setText("KELOLA TUGAS");

        labelPeriode.setText("Periode");

        comboBoxPeriode.addActionListener(this::comboBoxPeriodeActionPerformed);

        labelJadwal.setText("Jadwal");

        comboBoxJadwal.addActionListener(this::comboBoxJadwalActionPerformed);

        labelDataTugas.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        labelDataTugas.setText("Data Tugas");

        tableTugas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "No", "Judul", "Mata kuliah", "Dibuat ", "Batas Kumpul", "Status"
            }
        ));
        jScrollPane1.setViewportView(tableTugas);

        labelJudul.setText("Judul");

        labelDeskripsi.setText("Deskripsi");

        labelBatasKumpul.setText("Batas Kumpul");

        textFieldJudul.addActionListener(this::textFieldJudulActionPerformed);

        jTextField1.addActionListener(this::jTextField1ActionPerformed);

        textFieldBatasKumpul.addActionListener(this::textFieldBatasKumpulActionPerformed);

        labelFormatWaktu.setText("format yyyy-mm-dd hh:mm");

        buttonBaru.setText("Baru");
        buttonBaru.addActionListener(this::buttonBaruActionPerformed);

        buttonSimpan.setText("Simpan");
        buttonSimpan.addActionListener(this::buttonSimpanActionPerformed);

        buttonHapus.setText("Hapus");
        buttonHapus.addActionListener(this::buttonHapusActionPerformed);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "No", "NIM", "Nama", "Waktu Kumpul"
            }
        ));
        jScrollPane2.setViewportView(jTable1);

        labelPengumpulan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        labelPengumpulan.setText("Pengumpulan:");

        labelTugasDIkumpul.setText("-");

        buttonKembali.setText("Kembali");
        buttonKembali.addActionListener(this::buttonKembaliActionPerformed);

        btnKembali.setText("Kembali");
        btnKembali.addActionListener(this::btnKembaliActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(buttonKembali)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(labelPengumpulan)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(labelTugasDIkumpul, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(labelDataTugas)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(labelPeriode)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(comboBoxPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(32, 32, 32)
                            .addComponent(labelJadwal)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(comboBoxJadwal, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(labelJudul)
                                    .addComponent(labelDeskripsi)
                                    .addComponent(labelBatasKumpul))
                                .addGap(27, 27, 27)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(textFieldBatasKumpul, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(labelFormatWaktu))
                                    .addComponent(textFieldJudul)
                                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 303, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(buttonHapus))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(buttonBaru)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 511, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(buttonSimpan)))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(labelKelolaTugas)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnKembali))
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(17, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(labelKelolaTugas)
                    .addComponent(btnKembali))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(labelPeriode)
                    .addComponent(comboBoxPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(labelJadwal)
                    .addComponent(comboBoxJadwal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(17, 17, 17)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(labelDataTugas)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(labelJudul)
                            .addComponent(textFieldJudul, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(buttonBaru))
                        .addGap(8, 8, 8)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(labelDeskripsi)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(buttonSimpan))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(118, 118, 118)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(buttonHapus)
                            .addComponent(labelBatasKumpul)
                            .addComponent(textFieldBatasKumpul, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(labelFormatWaktu))))
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(labelPengumpulan)
                    .addComponent(labelTugasDIkumpul))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(buttonKembali)
                .addContainerGap(23, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void comboBoxPeriodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboBoxPeriodeActionPerformed
        if (!isLoading && comboBoxPeriode.getSelectedIndex() >= 0) {
            int idPeriode = listPeriode.get(comboBoxPeriode.getSelectedIndex()).idPeriode;
            loadComboJadwal(idPeriode);
            muatDataTugas();
        }
    }//GEN-LAST:event_comboBoxPeriodeActionPerformed

    private void comboBoxJadwalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboBoxJadwalActionPerformed
        if (!isLoading) {
            muatDataTugas();
        }
    }//GEN-LAST:event_comboBoxJadwalActionPerformed

    private void textFieldJudulActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textFieldJudulActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_textFieldJudulActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void textFieldBatasKumpulActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textFieldBatasKumpulActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_textFieldBatasKumpulActionPerformed

    private void buttonBaruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonBaruActionPerformed
        resetFormInput();
        textFieldJudul.requestFocus();
    }//GEN-LAST:event_buttonBaruActionPerformed

    private void buttonSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonSimpanActionPerformed
        int idxJadwal = comboBoxJadwal.getSelectedIndex();
        if (idxJadwal < 0 || listJadwal.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih jadwal terlebih dahulu.");
            return;
        }

        String batasStr = textFieldBatasKumpul.getText().trim();
        LocalDateTime batasKumpul = null;
        if (!batasStr.isEmpty()) {
            try {
                batasKumpul = LocalDateTime.parse(batasStr, fmt);
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this, "Format Batas Kumpul harus yyyy-MM-dd HH:mm (contoh: 2026-12-25 23:59)");
                return;
            }
        }

        viewModel.setJudul(textFieldJudul.getText());
        viewModel.setDeskripsi(jTextField1.getText());
        viewModel.setBatasKumpul(batasKumpul);

        int idJadwal = listJadwal.get(idxJadwal).idJadwal;
        boolean sukses = viewModel.simpan(idJadwal);

        if (sukses) {
            JOptionPane.showMessageDialog(this, viewModel.getPesan());
            refreshTabelTugas();
            resetFormInput();
        } else {
            JOptionPane.showMessageDialog(this, viewModel.getPesan(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_buttonSimpanActionPerformed

    private void buttonHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonHapusActionPerformed
        int idxJadwal = comboBoxJadwal.getSelectedIndex();
        if (idxJadwal < 0 || listJadwal.isEmpty()) return;

        if (viewModel.getTugasTerpilih() == null) {
            JOptionPane.showMessageDialog(this, "Pilih tugas di tabel terlebih dahulu.");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Hapus tugas \"" + viewModel.getTugasTerpilih().getJudul() + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            int idJadwal = listJadwal.get(idxJadwal).idJadwal;
            if (viewModel.hapus(idJadwal)) {
                JOptionPane.showMessageDialog(this, viewModel.getPesan());
                refreshTabelTugas();
                resetFormInput();
            } else {
                JOptionPane.showMessageDialog(this, viewModel.getPesan(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    
    }//GEN-LAST:event_buttonHapusActionPerformed

    private void buttonKembaliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonKembaliActionPerformed
        this.dispose();
    }//GEN-LAST:event_buttonKembaliActionPerformed

    private void btnKembaliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKembaliActionPerformed
        dispose();
    }//GEN-LAST:event_btnKembaliActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new TugasAdminView().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKembali;
    private javax.swing.JButton buttonBaru;
    private javax.swing.JButton buttonHapus;
    private javax.swing.JButton buttonKembali;
    private javax.swing.JButton buttonSimpan;
    private javax.swing.JComboBox<String> comboBoxJadwal;
    private javax.swing.JComboBox<String> comboBoxPeriode;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JLabel labelBatasKumpul;
    private javax.swing.JLabel labelDataTugas;
    private javax.swing.JLabel labelDeskripsi;
    private javax.swing.JLabel labelFormatWaktu;
    private javax.swing.JLabel labelJadwal;
    private javax.swing.JLabel labelJudul;
    private javax.swing.JLabel labelKelolaTugas;
    private javax.swing.JLabel labelPengumpulan;
    private javax.swing.JLabel labelPeriode;
    private javax.swing.JLabel labelTugasDIkumpul;
    private javax.swing.JTable tableTugas;
    private javax.swing.JTextField textFieldBatasKumpul;
    private javax.swing.JTextField textFieldJudul;
    // End of variables declaration//GEN-END:variables
}
