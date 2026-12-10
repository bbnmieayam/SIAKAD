/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import config.DatabaseConnection;
import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.Kst;
import viewmodel.KstViewModel;
/**
 *
 * @author robbe
 */
public class KstAdminView extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(KstAdminView.class.getName());
    
    private KstViewModel viewModel;
    private final List<PeriodeItem> listPeriode = new ArrayList<>();
    private final List<MahasiswaItem> listMahasiswa = new ArrayList<>();
    private final List<JadwalItem> listJadwal = new ArrayList<>();
    private boolean isLoading = false;
    /**
     * Creates new form KstAdminView
     */
    public KstAdminView() {
        initComponents();
        setLocationRelativeTo(null);
        initDataAwal();
    }
    
    private void initDataAwal() {
        isLoading = true;
        loadComboPeriode();
        loadComboMahasiswa();
        isLoading = false;

        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && viewModel != null) {
                int row = jTable1.getSelectedRow();
                if (row >= 0 && row < viewModel.getDaftarKst().size()) {
                    viewModel.pilihKst(viewModel.getDaftarKst().get(row));
                } else {
                    viewModel.pilihKst(null);
                }
            }
        });

        muatUlangSesiKst();
    }

    private void muatUlangSesiKst() {
        int idxPeriode = jComboBox1.getSelectedIndex();
        int idxMhs = jComboBox2.getSelectedIndex();

        if (idxPeriode < 0 || idxMhs < 0 || listPeriode.isEmpty() || listMahasiswa.isEmpty()) {
            kosongkanTabel();
            jLabel11.setText("-");
            return;
        }

        int idPeriode = listPeriode.get(idxPeriode).idPeriode;
        int idMahasiswa = listMahasiswa.get(idxMhs).idMahasiswa;

        viewModel = new KstViewModel(idMahasiswa, idPeriode);
        viewModel.load();

        loadComboJadwal(idPeriode);
        refreshTabelDanSks();

        if (!viewModel.getPesan().isEmpty()) {
            tampilkanStatus(viewModel.getPesan(), true);
        } else {
            tampilkanStatus("Data KST berhasil dimuat.", false);
        }
    }

    private void refreshTabelDanSks() {
        kosongkanTabel();
        if (viewModel == null) return;

        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

        int no = 1;
        for (Kst k : viewModel.getDaftarKst()) {
            String tgl = (k.getTglAmbil() != null) ? k.getTglAmbil().format(fmt) : "-";
            model.addRow(new Object[]{
                no++,
                k.getKodeMk(),
                k.getNamaMk(),
                k.getKelas(),
                k.getSks(),
                tgl
            });
        }

        jLabel11.setText(String.valueOf(viewModel.getTotalSks()));
    }

    private void kosongkanTabel() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
    }

    private void tampilkanStatus(String pesan, boolean isError) {
        labelStatus.setText(pesan);
        labelStatus.setForeground(isError ? new Color(200, 0, 0) : new Color(0, 128, 0));
    }

    private void loadComboPeriode() {
    listPeriode.clear();
    DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
    String sql = "SELECT * FROM periode ORDER BY id_periode DESC";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        java.sql.ResultSetMetaData md = rs.getMetaData();
        int jmlKolom = md.getColumnCount();

        while (rs.next()) {
            StringBuilder label = new StringBuilder();
            for (int i = 1; i <= jmlKolom; i++) {
                String kolom = md.getColumnLabel(i);
                if (kolom.equalsIgnoreCase("id_periode")) continue;
                String nilai = rs.getString(i);
                if (nilai == null) continue;
                if (label.length() > 0) label.append(" ");
                label.append(nilai);
            }
            PeriodeItem p = new PeriodeItem(rs.getInt("id_periode"), label.toString());
            listPeriode.add(p);
            model.addElement(p.namaPeriode);
        }
    } catch (SQLException e) {
        tampilkanStatus("Gagal memuat Periode: " + e.getMessage(), true);
    }
    jComboBox1.setModel(model);
}

    private void loadComboMahasiswa() {
        listMahasiswa.clear();
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        String sql = "SELECT id_mahasiswa, nim, nama FROM mahasiswa ORDER BY nim ASC";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                MahasiswaItem m = new MahasiswaItem(
                        rs.getInt("id_mahasiswa"),
                        rs.getString("nim"),
                        rs.getString("nama")
                );
                listMahasiswa.add(m);
                model.addElement(m.nim + " - " + m.nama);
            }
        } catch (SQLException e) {
            tampilkanStatus("Gagal memuat Mahasiswa: " + e.getMessage(), true);
        }
        jComboBox2.setModel(model);
    }

    private void loadComboJadwal(int idPeriode) {
        isLoading = true;
        listJadwal.clear();
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement("-- Pilih Jadwal Kelas --");

        String sql = "SELECT j.id_jadwal, j.kelas, j.kuota, mk.kode_mk, mk.nama_mk, mk.sks, " +
                     "(SELECT COUNT(*) FROM kst k WHERE k.id_jadwal = j.id_jadwal) AS terisi " +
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
                            rs.getString("kelas"),
                            rs.getInt("sks"),
                            rs.getInt("kuota"),
                            rs.getInt("terisi")
                    );
                    listJadwal.add(j);
                    model.addElement(j.toString());
                }
            }
        } catch (SQLException e) {
            tampilkanStatus("Gagal memuat Jadwal: " + e.getMessage(), true);
        }

        jComboBox3.setModel(model);
        jComboBox3.setSelectedIndex(0);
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

    private static class MahasiswaItem {
        int idMahasiswa;
        String nim;
        String nama;
        MahasiswaItem(int idMahasiswa, String nim, String nama) {
            this.idMahasiswa = idMahasiswa;
            this.nim = nim;
            this.nama = nama;
        }
    }

    private static class JadwalItem {
        int idJadwal;
        String kodeMk;
        String namaMk;
        String kelas;
        int sks;
        int kuota;
        int terisi;

        JadwalItem(int idJadwal, String kodeMk, String namaMk, String kelas, int sks, int kuota, int terisi) {
            this.idJadwal = idJadwal;
            this.kodeMk = kodeMk;
            this.namaMk = namaMk;
            this.kelas = kelas;
            this.sks = sks;
            this.kuota = kuota;
            this.terisi = terisi;
        }

        @Override
        public String toString() {
            return kodeMk + " - " + namaMk + " (" + kelas + ") [" + sks + " SKS | Kuota: " + terisi + "/" + kuota + "]";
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

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jComboBox1 = new javax.swing.JComboBox<>();
        jComboBox2 = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel4 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jComboBox3 = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jSeparator3 = new javax.swing.JSeparator();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        labelStatus = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        btnKembali = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("KARTU STUDI (KST)");

        jLabel2.setText("Periode");

        jLabel3.setText("Mahasiswa");

        jComboBox1.addActionListener(this::jComboBox1ActionPerformed);

        jComboBox2.addActionListener(this::jComboBox2ActionPerformed);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "No", "Kode MK", "Nama mata kuliah", "Kelas", "SKS", "Tanggal Ambil"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(jTable1);

        jLabel4.setText("Total SKS: ");

        jButton1.setText("Batalkan MK terpilih");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jLabel5.setText("Ambil mata kuliah");

        jLabel6.setText("Jadwal Kelas:");

        jComboBox3.addActionListener(this::jComboBox3ActionPerformed);

        jLabel7.setText("Aturan KST");

        jLabel8.setText("Maks. 24 SKS / Periode");

        jLabel9.setText("1 kelas hanya sekali");

        jLabel10.setText("Kuota kelas tidak boleh penuh");

        labelStatus.setText("-");

        jLabel11.setText("-");

        btnKembali.setText("Kembali");
        btnKembali.addActionListener(this::btnKembaliActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator1)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jComboBox2, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jSeparator3))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(jLabel1)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnKembali))
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 488, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(jLabel6)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(jLabel8)
                                    .addGap(32, 32, 32)
                                    .addComponent(jLabel9)
                                    .addGap(29, 29, 29)
                                    .addComponent(jLabel10))
                                .addComponent(labelStatus))
                            .addGap(0, 0, Short.MAX_VALUE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(120, 120, 120)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton1)
                            .addComponent(jSeparator2))))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(btnKembali))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jButton1)
                    .addComponent(jLabel11))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel5)
                            .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel7))
                    .addComponent(jSeparator3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(jLabel9)
                    .addComponent(jLabel10))
                .addGap(18, 18, 18)
                .addComponent(labelStatus)
                .addContainerGap(9, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        if (!isLoading) {
            muatUlangSesiKst();
        }
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jComboBox2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox2ActionPerformed
        if (!isLoading) {
            muatUlangSesiKst();
        }
    }//GEN-LAST:event_jComboBox2ActionPerformed

    private void jComboBox3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox3ActionPerformed
        if (isLoading || jComboBox3.getSelectedIndex() <= 0 || viewModel == null) {
            return;
        }

        int idxJadwal = jComboBox3.getSelectedIndex() - 1;
        if (idxJadwal >= 0 && idxJadwal < listJadwal.size()) {
            JadwalItem jadwal = listJadwal.get(idxJadwal);
            boolean sukses = viewModel.ambilMataKuliah(jadwal.idJadwal, jadwal.sks, jadwal.kuota);

            tampilkanStatus(viewModel.getPesan(), !sukses);

            if (sukses) {
                refreshTabelDanSks();
                int idPeriode = listPeriode.get(jComboBox1.getSelectedIndex()).idPeriode;
                loadComboJadwal(idPeriode);
            } else {
                isLoading = true;
                jComboBox3.setSelectedIndex(0);
                isLoading = false;
            }
        }
    }//GEN-LAST:event_jComboBox3ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        if (viewModel == null) return;

        if (viewModel.getKstTerpilih() == null) {
            tampilkanStatus("Pilih mata kuliah di tabel terlebih dahulu.", true);
            return;
        }

        Kst terpilih = viewModel.getKstTerpilih();
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Batalkan mata kuliah " + terpilih.getKodeMk() + " - " + terpilih.getNamaMk() + "?",
                "Konfirmasi Pembatalan",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            boolean sukses = viewModel.batalAmbil();
            tampilkanStatus(viewModel.getPesan(), !sukses);

            if (sukses) {
                refreshTabelDanSks();
                int idPeriode = listPeriode.get(jComboBox1.getSelectedIndex()).idPeriode;
                loadComboJadwal(idPeriode);
            }
        }
    }//GEN-LAST:event_jButton1ActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new KstAdminView().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKembali;
    private javax.swing.JButton jButton1;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel labelStatus;
    // End of variables declaration//GEN-END:variables
}
