/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import java.awt.Color;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Dosen;
import model.Jadwal;
import model.Nilai;
import viewmodel.DosenViewModel;
import viewmodel.NilaiViewModel;

/**
 *
 * @author marwi
 */
public class NilaiDosenView extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(NilaiDosenView.class.getName());

    private final NilaiViewModel nilaiViewModel = new NilaiViewModel();
    private final DosenViewModel dosenViewModel = new DosenViewModel();
    private int idUser = 0;
    private List<Jadwal> daftarJadwal = new ArrayList<>();   // urutannya sama dengan isi ComboBox
    private List<Nilai> daftarNilai = new ArrayList<>();     // urutannya sama dengan baris tabel
    private boolean sedangMengisiCombo = false;              // supaya ComboBox tidak memuat tabel saat sedang diisi

    /**
     * Creates new form NilaiDosenView
     */
    public NilaiDosenView() {
        initComponents();
        siapkanForm();
    }

    // dipakai dari menu dosen: new NilaiDosenView(user.getIdUser())
    public NilaiDosenView(int idUser) {
        this();
        this.idUser = idUser;
        muatJadwal();
    }

    // menyiapkan form: tutup form tidak mematikan aplikasi, tabel tidak bisa diedit, klik baris mengisi form
    private void siapkanForm() {
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"NIM", "Nama", "Tugas", "UTS", "UAS", "Akhir", "Huruf"}, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
        tableInputNilai.setModel(model);
        tableInputNilai.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableInputNilai.getColumnModel().getColumn(0).setPreferredWidth(110);   // NIM
        tableInputNilai.getColumnModel().getColumn(1).setPreferredWidth(170);   // Nama

        DefaultTableCellRenderer tengah = new DefaultTableCellRenderer();
        tengah.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 2; i < model.getColumnCount(); i++) {
            tableInputNilai.getColumnModel().getColumn(i).setCellRenderer(tengah);
        }

        // klik baris tabel -> nilai mahasiswa itu muncul di kolom Tugas, UTS, UAS
        tableInputNilai.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int baris = tableInputNilai.getSelectedRow();
            if (baris >= 0 && baris < daftarNilai.size()) {
                isiFormDariBaris(baris);
            }
        });

        jLabel2.setText("Akhir = 30% Tugas + 30% UTS + 40% UAS");
        kosongkanForm();
        labelStatus.setText("");
    }

    // mengambil jadwal yang diajar dosen yang login lalu mengisi ComboBox
    private void muatJadwal() {
        try {
            Dosen dosen = dosenViewModel.getByIdUser(idUser);
            if (dosen == null) {
                JOptionPane.showMessageDialog(this, "Data dosen untuk akun ini belum ada", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            daftarJadwal = nilaiViewModel.getJadwalDosen(dosen.getIdDosen());

            sedangMengisiCombo = true;
            try {
                comboBoxJadwalKelas.removeAllItems();
                for (Jadwal jadwal : daftarJadwal) {
                    comboBoxJadwalKelas.addItem(nilaiViewModel.labelJadwal(jadwal));
                }
            } finally {
                sedangMengisiCombo = false;
            }

            if (daftarJadwal.isEmpty()) {
                labelStatus.setForeground(Color.RED);
                labelStatus.setText("Belum ada jadwal untuk dosen ini.");
            } else {
                muatNilai();
            }
        } catch (SQLException e) {
            tampilkanError(e);
        }
    }

    // mengisi tabel dengan mahasiswa pada jadwal yang dipilih di ComboBox
    private void muatNilai() {
        DefaultTableModel model = (DefaultTableModel) tableInputNilai.getModel();
        model.setRowCount(0);
        daftarNilai = new ArrayList<>();

        int indeks = comboBoxJadwalKelas.getSelectedIndex();
        if (indeks < 0 || indeks >= daftarJadwal.size()) {
            return;
        }

        try {
            daftarNilai = nilaiViewModel.getNilaiByJadwal(daftarJadwal.get(indeks).getIdJadwal());
            for (Nilai nilai : daftarNilai) {
                model.addRow(nilaiViewModel.barisDosen(nilai));
            }
        } catch (SQLException e) {
            tampilkanError(e);
        }
    }

    private void isiFormDariBaris(int baris) {
        Nilai nilai = daftarNilai.get(baris);
        labelMahasiswaTerpilih.setText(nilai.getNamaMahasiswa());
        textFieldTugas.setText(nilaiViewModel.formatIsian(nilai.getNilaiTugas()));
        textFieldUts.setText(nilaiViewModel.formatIsian(nilai.getNilaiUts()));
        textFieldUas.setText(nilaiViewModel.formatIsian(nilai.getNilaiUas()));
        labelStatus.setText("");
    }

    private void kosongkanForm() {
        labelMahasiswaTerpilih.setText("-");
        textFieldTugas.setText("");
        textFieldUts.setText("");
        textFieldUas.setText("");
        tableInputNilai.clearSelection();
    }

    private void tampilkanError(SQLException e) {
        JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        labelInputNilai = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableInputNilai = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        comboBoxJadwalKelas = new javax.swing.JComboBox<>();
        labelNilaiMahasiswaTerpilih = new javax.swing.JLabel();
        labelMahasiswaTerpilih = new javax.swing.JLabel();
        labelTugas = new javax.swing.JLabel();
        textFieldTugas = new javax.swing.JTextField();
        labelUts = new javax.swing.JLabel();
        textFieldUts = new javax.swing.JTextField();
        labelUas = new javax.swing.JLabel();
        textFieldUas = new javax.swing.JTextField();
        buttonSimpan = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        labelStatus = new javax.swing.JLabel();
        buttonKembali = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        comboBoxPeriode = new javax.swing.JComboBox<>();
        labelRingkasan = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        labelInputNilai.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        labelInputNilai.setText("PENILAIAN");

        tableInputNilai.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "NIM", "Nama", "Tugas", "UTS", "UAS", "Akhir", "Huruf"
            }
        ));
        jScrollPane1.setViewportView(tableInputNilai);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setText("Jadwal Kelas");

        comboBoxJadwalKelas.addActionListener(this::comboBoxJadwalKelasActionPerformed);

        labelNilaiMahasiswaTerpilih.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        labelNilaiMahasiswaTerpilih.setText("Nilai Mahasiswa Terpilih: ");

        labelMahasiswaTerpilih.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        labelMahasiswaTerpilih.setText("-");

        labelTugas.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        labelTugas.setText("Tugas");

        textFieldTugas.addActionListener(this::textFieldTugasActionPerformed);

        labelUts.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        labelUts.setText("UTS");

        textFieldUts.addActionListener(this::textFieldUtsActionPerformed);

        labelUas.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        labelUas.setText("UAS");

        textFieldUas.addActionListener(this::textFieldUasActionPerformed);

        buttonSimpan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        buttonSimpan.setText("Simpan");
        buttonSimpan.addActionListener(this::buttonSimpanActionPerformed);

        jLabel2.setText("Akhir = 30% Tugas + 30% UTS + 40% UAS / 3");

        jLabel3.setText("Konversi Huruf A >= 85     B >= 75     C >= 60      D >= 50     E < 50");

        labelStatus.setText("-");

        buttonKembali.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        buttonKembali.setText("Kembali");
        buttonKembali.addActionListener(this::buttonKembaliActionPerformed);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setText("Periode");

        labelRingkasan.setText("-");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(labelStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(451, 451, 451)
                        .addComponent(buttonKembali))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel3)
                        .addComponent(jLabel2)
                        .addComponent(labelInputNilai)
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(labelNilaiMahasiswaTerpilih)
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(labelTugas)
                                    .addGap(18, 18, 18)
                                    .addComponent(textFieldTugas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(labelMahasiswaTerpilih, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(labelRingkasan)
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(labelUts)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                            .addComponent(textFieldUts, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(36, 36, 36)
                                            .addComponent(labelUas)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(textFieldUas, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGap(29, 29, 29)
                                    .addComponent(buttonSimpan))))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(comboBoxPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel1)
                                .addGap(18, 18, 18)
                                .addComponent(comboBoxJadwalKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 557, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(labelInputNilai)
                .addGap(11, 11, 11)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(comboBoxJadwalKelas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(comboBoxPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(labelRingkasan)
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(labelNilaiMahasiswaTerpilih)
                    .addComponent(labelMahasiswaTerpilih))
                .addGap(10, 10, 10)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(labelTugas)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(textFieldTugas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(labelUts)
                        .addComponent(textFieldUts, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(labelUas)
                        .addComponent(textFieldUas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(buttonSimpan)))
                .addGap(22, 22, 22)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(labelStatus)
                    .addComponent(buttonKembali))
                .addContainerGap(24, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void comboBoxJadwalKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboBoxJadwalKelasActionPerformed
        if (sedangMengisiCombo) {
            return;
        }
        kosongkanForm();
        labelStatus.setText("");
        muatNilai();
    }//GEN-LAST:event_comboBoxJadwalKelasActionPerformed

    private void textFieldUtsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textFieldUtsActionPerformed
        textFieldUas.requestFocus();
    }//GEN-LAST:event_textFieldUtsActionPerformed

    private void textFieldTugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textFieldTugasActionPerformed
        textFieldUts.requestFocus();
    }//GEN-LAST:event_textFieldTugasActionPerformed

    private void textFieldUasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textFieldUasActionPerformed
        buttonSimpan.doClick();
    }//GEN-LAST:event_textFieldUasActionPerformed

    private void buttonSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonSimpanActionPerformed
        int baris = tableInputNilai.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih mahasiswa pada tabel terlebih dahulu", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Nilai nilai = daftarNilai.get(baris);
            nilaiViewModel.simpan(nilai.getIdKst(),
                    textFieldTugas.getText(),
                    textFieldUts.getText(),
                    textFieldUas.getText());

            muatNilai();                                        // ambil ulang agar Akhir dan Huruf terbarui
            tableInputNilai.setRowSelectionInterval(baris, baris);

            labelStatus.setForeground(new Color(33, 115, 49));  // hijau
            labelStatus.setText("Nilai " + nilai.getNamaMahasiswa() + " berhasil disimpan.");
        } catch (IllegalArgumentException e) {
            labelStatus.setForeground(Color.RED);
            labelStatus.setText(e.getMessage());
        } catch (SQLException e) {
            tampilkanError(e);
        }
    }//GEN-LAST:event_buttonSimpanActionPerformed

    private void buttonKembaliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonKembaliActionPerformed
        dispose();
    }//GEN-LAST:event_buttonKembaliActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new NilaiDosenView().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton buttonKembali;
    private javax.swing.JButton buttonSimpan;
    private javax.swing.JComboBox<String> comboBoxJadwalKelas;
    private javax.swing.JComboBox<String> comboBoxPeriode;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel labelInputNilai;
    private javax.swing.JLabel labelMahasiswaTerpilih;
    private javax.swing.JLabel labelNilaiMahasiswaTerpilih;
    private javax.swing.JLabel labelRingkasan;
    private javax.swing.JLabel labelStatus;
    private javax.swing.JLabel labelTugas;
    private javax.swing.JLabel labelUas;
    private javax.swing.JLabel labelUts;
    private javax.swing.JTable tableInputNilai;
    private javax.swing.JTextField textFieldTugas;
    private javax.swing.JTextField textFieldUas;
    private javax.swing.JTextField textFieldUts;
    // End of variables declaration//GEN-END:variables
}
