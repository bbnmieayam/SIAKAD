/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import viewmodel.KstViewModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.time.format.DateTimeFormatter;
import config.DatabaseConnection;
import dao.MahasiswaDAO;
import dao.PeriodeDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import model.Mahasiswa;
import model.Periode;
/**
 *
 * @author robbe
 */
public class KstView extends javax.swing.JFrame {
    
   private static final java.util.logging.Logger logger =
    java.util.logging.Logger.getLogger(KstView.class.getName());
   private KstViewModel vm;

    private DefaultTableModel model;
    /**
     * Creates new form KstAdminView
     */
    private final List<Periode> listPeriode = new ArrayList<>();
    private final List<JadwalItem> listJadwal = new ArrayList<>();
    private int idMahasiswa = -1;
    private boolean isLoading = false;

    /** Konstruktor tanpa argumen (untuk NetBeans designer). */
    public KstView() {
        this(-1);
    }

    /** Dipakai dari menu mahasiswa: new KstView(user.getIdUser()). */
    public KstView(int idUser) {
        initComponents();
        setLocationRelativeTo(null);
        aturTabel();
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && vm != null) {
                int row = jTable1.getSelectedRow();
                vm.pilihKst(row >= 0 && row < vm.getDaftarKst().size()
                        ? vm.getDaftarKst().get(row) : null);
            }
        });
        jComboBox1.addActionListener(e -> {
            if (!isLoading) {
                muatSesi();
            }
        });
        cariMahasiswa(idUser);
    }

    private void cariMahasiswa(int idUser) {
        if (idUser <= 0) {
            labelStatus.setText("Akun mahasiswa tidak dikenali.");
            return;
        }
        try {
            Mahasiswa m = new MahasiswaDAO().getByIdUser(idUser);
            if (m == null) {
                labelStatus.setText("Akun ini belum terhubung ke data mahasiswa.");
                return;
            }
            idMahasiswa = m.getIdMahasiswa();
            nama.setText(m.getNim() + " - " + m.getNama());
            muatPeriode();
        } catch (SQLException e) {
            labelStatus.setText("Gagal memuat data mahasiswa.");
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatPeriode() throws SQLException {
        isLoading = true;
        listPeriode.clear();
        DefaultComboBoxModel<String> cb = new DefaultComboBoxModel<>();
        int pilih = 0;
        boolean ditemukan = false;
        for (Periode p : new PeriodeDAO().findAll()) {
            if (p.isAktif() && !ditemukan) {
                ditemukan = true;
                pilih = listPeriode.size();
            }
            listPeriode.add(p);
            cb.addElement(p.toString());
        }
        jComboBox1.setModel(cb);
        if (!listPeriode.isEmpty()) {
            jComboBox1.setSelectedIndex(pilih);
        }
        isLoading = false;
        muatSesi();
    }

    private void muatSesi() {
        int idx = jComboBox1.getSelectedIndex();
        if (idMahasiswa <= 0 || idx < 0 || idx >= listPeriode.size()) {
            model.setRowCount(0);
            return;
        }
        int idPeriode = listPeriode.get(idx).getIdPeriode();
        vm = new KstViewModel(idMahasiswa, idPeriode);
        muatJadwal(idPeriode);
        muatData();
    }

    private void muatJadwal(int idPeriode) {
        isLoading = true;
        listJadwal.clear();
        DefaultComboBoxModel<String> cb = new DefaultComboBoxModel<>();
        cb.addElement("-- Pilih Jadwal Kelas --");
        String sql = "SELECT j.id_jadwal, j.kelas, j.kuota, mk.kode_mk, mk.nama_mk, mk.sks, "
                + "(SELECT COUNT(*) FROM kst k WHERE k.id_jadwal = j.id_jadwal) AS terisi "
                + "FROM jadwal j JOIN mata_kuliah mk ON j.id_mk = mk.id_mk "
                + "WHERE j.id_periode = ? ORDER BY mk.kode_mk, j.kelas";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPeriode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JadwalItem j = new JadwalItem(rs.getInt("id_jadwal"),
                            rs.getString("kode_mk"), rs.getString("nama_mk"),
                            rs.getString("kelas"), rs.getInt("sks"),
                            rs.getInt("kuota"), rs.getInt("terisi"));
                    listJadwal.add(j);
                    cb.addElement(j.toString());
                }
            }
        } catch (SQLException e) {
            labelStatus.setText("Gagal memuat jadwal: " + e.getMessage());
        }
        jComboBox3.setModel(cb);
        jComboBox3.setSelectedIndex(0);
        isLoading = false;
    }

    private static class JadwalItem {
        final int idJadwal, sks, kuota, terisi;
        final String kodeMk, namaMk, kelas;

        JadwalItem(int idJadwal, String kodeMk, String namaMk, String kelas,
                   int sks, int kuota, int terisi) {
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
            return kodeMk + " - " + namaMk + " (" + kelas + ") [" + sks
                    + " SKS | Kuota: " + terisi + "/" + kuota + "]";
        }
    }
    private void aturTabel() {

    model = new DefaultTableModel(
        new Object[][]{},
        new String[]{
            "No",
            "Kode MK",
            "Nama Mata Kuliah",
            "Kelas",
            "SKS",
            "Tanggal Ambil"
        }
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    jTable1.setModel(model);

    jTable1.setSelectionMode(
        javax.swing.ListSelectionModel.SINGLE_SELECTION
    );
}
    private void muatData() {

    try {

        vm.load();

        model.setRowCount(0);

        int no = 1;

        DateTimeFormatter formatter =
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

        for (var k : vm.getDaftarKst()) {

        model.addRow(new Object[]{
        no++,
        k.getKodeMk(),
        k.getNamaMk(),
        k.getKelas(),
        k.getSks(),
        k.getTglAmbil() != null
            ? k.getTglAmbil().format(formatter)
            : "-"
    });
}
            

        // Menampilkan total SKS
        jLabel11.setText(String.valueOf(vm.getTotalSks()));

        // Menampilkan status
        labelStatus.setText(vm.getPesan());
        
        

    } catch (Exception e) {

        labelStatus.setText("Gagal memuat data KST.");

        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Kesalahan",
            JOptionPane.ERROR_MESSAGE
        );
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
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel4 = new javax.swing.JLabel();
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
        nama = new javax.swing.JLabel();
        Batal = new javax.swing.JButton();
        ambil = new javax.swing.JButton();
        Keluar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("KARTU STUDI ");

        jLabel2.setText("Periode");

        jLabel3.setText("Mahasiswa");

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

        jLabel5.setText("Ambil mata kuliah");

        jLabel6.setText("Jadwal Kelas:");

        jLabel7.setText("Aturan KST");

        jLabel8.setText("Maks. 24 SKS / Periode");

        jLabel9.setText("1 kelas hanya sekali");

        jLabel10.setText("Kuota kelas tidak boleh penuh");

        labelStatus.setText("-");

        jLabel11.setText("-");

        nama.setText("-");

        Batal.setText("Batalkan MK terpilih");
        Batal.addActionListener(this::BatalActionPerformed);

        ambil.setText("Ambil");
        ambil.addActionListener(this::ambilActionPerformed);

        Keluar.setText("Keluar");
        Keluar.addActionListener(this::KeluarActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator1)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jSeparator3))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(120, 120, 120)
                                .addComponent(jSeparator2))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(100, 100, 100)
                                .addComponent(Batal)
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel3)
                                .addGap(18, 18, 18)
                                .addComponent(nama, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel1)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 488, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(ambil))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel8)
                                .addGap(32, 32, 32)
                                .addComponent(jLabel9)
                                .addGap(29, 29, 29)
                                .addComponent(jLabel10))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(labelStatus)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(Keluar)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(nama))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel11)
                    .addComponent(Batal))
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
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(ambil)
                        .addGap(18, 18, 18)
                        .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(jLabel9)
                    .addComponent(jLabel10))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(labelStatus)
                    .addComponent(Keluar))
                .addContainerGap(7, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BatalActionPerformed
          int baris = jTable1.getSelectedRow();

    if (baris == -1) {

        JOptionPane.showMessageDialog(
            this,
            "Pilih mata kuliah yang ingin dibatalkan."
        );

        return;
    }

    int konfirmasi = JOptionPane.showConfirmDialog(
        this,
        "Yakin ingin membatalkan mata kuliah ini?",
        "Konfirmasi",
        JOptionPane.YES_NO_OPTION
    );

    if (konfirmasi == JOptionPane.YES_OPTION) {
        vm.pilihKst(vm.getDaftarKst().get(baris));
        boolean ok = vm.batalAmbil();
        muatData();
        labelStatus.setText(vm.getPesan());
        if (ok) {
            muatJadwal(listPeriode.get(jComboBox1.getSelectedIndex()).getIdPeriode());
        }
    }
    }//GEN-LAST:event_BatalActionPerformed

    private void ambilActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ambilActionPerformed
       if (vm == null) {
        JOptionPane.showMessageDialog(this, "Pilih periode terlebih dahulu.");
        return;
       }
       if (jComboBox3.getSelectedIndex() <= 0) {

        JOptionPane.showMessageDialog(
            this,
            "Silakan pilih jadwal kelas terlebih dahulu."
        );

        return;
       }
       JadwalItem item = listJadwal.get(jComboBox3.getSelectedIndex() - 1);
        boolean ok = vm.ambilMataKuliah(item.idJadwal, item.sks, item.kuota);
        muatData();
        labelStatus.setText(vm.getPesan());
        if (ok) {
            muatJadwal(listPeriode.get(jComboBox1.getSelectedIndex()).getIdPeriode());
    }
       
    }//GEN-LAST:event_ambilActionPerformed

    private void KeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_KeluarActionPerformed
        int konfirmasi = JOptionPane.showConfirmDialog(
        this,
        "Apakah Anda yakin ingin keluar?",
        "Konfirmasi Keluar",
        JOptionPane.YES_NO_OPTION
    );

    if (konfirmasi == JOptionPane.YES_OPTION) {
        dispose();
    }
    }//GEN-LAST:event_KeluarActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new KstView().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Batal;
    private javax.swing.JButton Keluar;
    private javax.swing.JButton ambil;
    private javax.swing.JComboBox<String> jComboBox1;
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
    private javax.swing.JLabel nama;
    // End of variables declaration//GEN-END:variables
}
