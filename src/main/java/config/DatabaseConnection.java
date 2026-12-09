package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = env("SIAKAD_DB_URL",
            "jdbc:mysql://localhost:3306/siakad_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta");
    private static final String USER = env("SIAKAD_DB_USER", "root");
    private static final String PASSWORD = env("SIAKAD_DB_PASSWORD", "");

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String env(String key, String bawaan) {
        String nilai = System.getenv(key);
        return (nilai == null || nilai.isEmpty()) ? bawaan : nilai;
    }
}