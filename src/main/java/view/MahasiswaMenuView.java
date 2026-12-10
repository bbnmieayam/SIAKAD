package view;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import model.User;

public class MahasiswaMenuView extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MahasiswaMenuView.class.getName());

    private User userLogin; // akun mahasiswa yang sedang login

    public MahasiswaMenuView() {
        initComponents();
        setLocationRelativeTo(null);
    }

    // dipakai oleh LoginView setelah login berhasil
    public MahasiswaMenuView(User userLogin) {
        this();
        this.userLogin = userLogin;
        labelUser.setText(userLogin.getUsername());
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();
        labelJudul = new javax.swing.JLabel();
        labelMenuMahasiswa = new javax.swing.JLabel();
        labelUser = new javax.swing.JLabel();
        labelProsesAkademik = new javax.swing.JLabel();
        buttonKst = new javax.swing.JButton();
        buttonTugas = new javax.swing.JButton();
        buttonNilai = new javax.swing.JButton();
        buttonLogout = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 51, 255));

        labelJudul.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        labelJudul.setForeground(new java.awt.Color(255, 255, 255));
        labelJudul.setText("SIAKAD");

        labelMenuMahasiswa.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelMenuMahasiswa.setForeground(new java.awt.Color(255, 255, 255));
        labelMenuMahasiswa.setText("Menu Mahasiswa");

        labelUser.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        labelUser.setForeground(new java.awt.Color(255, 255, 255));
        labelUser.setText("User");

        labelProsesAkademik.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelProsesAkademik.setText("Proses Akademik");

        buttonKst.setText("KST");
        buttonKst.addActionListener(this::buttonKstActionPerformed);

        buttonTugas.setText("Tugas");
        buttonTugas.addActionListener(this::buttonTugasActionPerformed);

        buttonNilai.setText("Nilai");
        buttonNilai.addActionListener(this::buttonNilaiActionPerformed);

        buttonLogout.setText("Logout");
        buttonLogout.addActionListener(this::buttonLogoutActionPerformed);

        javax.swing.GroupLayout p = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(p);
        p.setHorizontalGroup(
            p.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(p.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(labelMenuMahasiswa)
                    .addGroup(p.createSequentialGroup()
                        .addComponent(labelJudul)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(labelUser)
                        .addGap(39, 39, 39)))
        );
        p.setVerticalGroup(
            p.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(p.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(labelJudul)
                    .addComponent(labelUser))
                .addGap(8, 8, 8)
                .addComponent(labelMenuMahasiswa)
                .addContainerGap(14, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createSequentialGroup()
                    .addGap(8, 8, 8)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(labelProsesAkademik)
                        .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 570, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(8, 8, 8))
                .addGroup(layout.createSequentialGroup()
                    .addGap(34, 34, 34)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(buttonLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(buttonKst, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(67, 67, 67)
                            .addComponent(buttonTugas, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(67, 67, 67)
                            .addComponent(buttonNilai, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGap(34, 34, 34))
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(labelProsesAkademik)
                .addGap(10, 10, 10)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(44, 44, 44)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(buttonKst, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(buttonTugas, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(buttonNilai, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(103, 103, 103)
                .addComponent(buttonLogout)
                .addGap(24, 24, 24)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void buttonKstActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonKstActionPerformed
        // ganti dengan form KST khusus mahasiswa kalau sudah dibuat
          bukaForm(new KstView(userLogin != null ? userLogin.getIdUser() : -1));
    }//GEN-LAST:event_buttonKstActionPerformed

    private void buttonTugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonTugasActionPerformed
        // ganti dengan form Tugas khusus mahasiswa kalau sudah dibuat
        bukaForm(new TugasView(userLogin != null ? userLogin.getIdUser() : -1));
    }//GEN-LAST:event_buttonTugasActionPerformed

    private void buttonNilaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonNilaiActionPerformed
        // ganti dengan form Nilai khusus mahasiswa kalau sudah dibuat
        bukaForm(new NilaiView(userLogin != null ? userLogin.getIdUser() : -1));
    }//GEN-LAST:event_buttonNilaiActionPerformed

    private void buttonLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonLogoutActionPerformed
        if (JOptionPane.showConfirmDialog(this, "Keluar dari aplikasi?", "Logout",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        new LoginView().setVisible(true);
        dispose();
    }//GEN-LAST:event_buttonLogoutActionPerformed

    private void bukaForm(JFrame form) {
        form.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        form.setLocationRelativeTo(this);
        form.setVisible(true);
    }
    
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new MahasiswaMenuView().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton buttonKst;
    private javax.swing.JButton buttonLogout;
    private javax.swing.JButton buttonNilai;
    private javax.swing.JButton buttonTugas;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel labelJudul;
    private javax.swing.JLabel labelMenuMahasiswa;
    private javax.swing.JLabel labelProsesAkademik;
    private javax.swing.JLabel labelUser;
    // End of variables declaration//GEN-END:variables
}
