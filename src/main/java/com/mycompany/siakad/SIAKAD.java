package com.mycompany.siakad;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.LoginView;


public class SIAKAD {

    public static void main(String[] args) {
        aturLookAndFeel();

        SwingUtilities.invokeLater(() -> {
            if (!cekKoneksiDatabase()) {
                System.exit(1);
            }
            new LoginView().setVisible(true);
        });
    }

    private static void aturLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            System.err.println("Gagal mengatur look and feel: " + e.getMessage());
        }
    }

    private static boolean cekKoneksiDatabase() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Tidak dapat terhubung ke database siakad_db.\n"
                    + "Pastikan MySQL (XAMPP) sudah berjalan dan database sudah diimpor.\n\n"
                    + "Detail: " + e.getMessage(),
                    "Koneksi Database Gagal", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}