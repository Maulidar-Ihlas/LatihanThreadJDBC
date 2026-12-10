package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL =
        "jdbc:mysql://localhost:3306/db_kampus?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = ""; // Sesuaikan dengan password MySQL Anda

    private static boolean tableInitialized = false;

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL, USER, PASS);
        if (!tableInitialized) {
            initTable(conn);
        }
        return conn;
    }

    private static synchronized void initTable(Connection conn) throws SQLException {
        if (tableInitialized) {
            return;
        }

        String sql = "CREATE TABLE IF NOT EXISTS mahasiswa ("
                   + "id INT PRIMARY KEY AUTO_INCREMENT, "
                   + "nim VARCHAR(20) NOT NULL UNIQUE, "
                   + "nama VARCHAR(100) NOT NULL, "
                   + "jurusan VARCHAR(80) NOT NULL, "
                   + "ipk DOUBLE NOT NULL"
                   + ")";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            tableInitialized = true;
        }
    }
}