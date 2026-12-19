package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class KoneksiDB {

    private static final String URL =
        "jdbc:mysql://localhost:3306/db_rental?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = ""; // kosong untuk XAMPP

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL, USER, PASS);
        siapkanTabel(conn);
        return conn;
    }

    private static void siapkanTabel(Connection conn) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS kendaraan ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "plat_nomor VARCHAR(15) NOT NULL UNIQUE, "
                + "merk VARCHAR(60) NOT NULL, "
                + "jenis VARCHAR(20) NOT NULL, "
                + "tarif_per_hari DOUBLE NOT NULL)";
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
        }
    }
}
