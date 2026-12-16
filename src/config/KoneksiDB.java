package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class KoneksiDB {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/db_laundry";
    private static final String USER = "root";
    private static final String PASS = "";
    private static Connection conn;

    public static Connection getConnection() {
        if (conn == null) {
            try {
                conn = DriverManager.getConnection(URL, USER, PASS);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Koneksi database gagal: " + e.getMessage());
            }
        }
        return conn;
    }
}
