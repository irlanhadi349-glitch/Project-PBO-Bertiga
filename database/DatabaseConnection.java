package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String HOST_URL = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String URL = "jdbc:mysql://localhost:3306/smart_warehouse_db?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String PING_URL = "jdbc:mysql://localhost:3306/smart_warehouse_db?useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=2000&socketTimeout=2000";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() {}

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed() || !connection.isValid(2)) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }

    public static boolean cekKoneksi() {
        try (Connection conn = DriverManager.getConnection(PING_URL, USER, PASSWORD)) {
            return conn.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    public synchronized void close() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ignored) {
            } finally {
                connection = null;
            }
        }
    }

    public static String inisialisasiDatabase() {
        try (Connection conn = DriverManager.getConnection(HOST_URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(
                    "CREATE DATABASE IF NOT EXISTS smart_warehouse_db "
                    + "CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            stmt.executeUpdate("USE smart_warehouse_db");

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS user ("
                    + "id_user INT AUTO_INCREMENT PRIMARY KEY, "
                    + "nama VARCHAR(100) NOT NULL, "
                    + "username VARCHAR(50) NOT NULL UNIQUE, "
                    + "password VARCHAR(100) NOT NULL, "
                    + "role ENUM('ADMIN', 'PETUGAS') NOT NULL"
                    + ") ENGINE=InnoDB");

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS supplier ("
                    + "id_supplier INT AUTO_INCREMENT PRIMARY KEY, "
                    + "nama_supplier VARCHAR(120) NOT NULL, "
                    + "alamat VARCHAR(200) NOT NULL, "
                    + "no_telp VARCHAR(30) NOT NULL"
                    + ") ENGINE=InnoDB");

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS barang ("
                    + "id_barang INT AUTO_INCREMENT PRIMARY KEY, "
                    + "kode_barang VARCHAR(30) NOT NULL UNIQUE, "
                    + "nama_barang VARCHAR(120) NOT NULL, "
                    + "satuan VARCHAR(30) NOT NULL, "
                    + "stok INT NOT NULL DEFAULT 0, "
                    + "stok_minimum INT NOT NULL DEFAULT 5, "
                    + "id_supplier INT NULL, "
                    + "FOREIGN KEY (id_supplier) REFERENCES supplier(id_supplier) ON DELETE SET NULL"
                    + ") ENGINE=InnoDB");

            boolean kolomSupplierBaruDitambahkan = false;
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT COUNT(*) FROM information_schema.COLUMNS "
                    + "WHERE TABLE_SCHEMA = 'smart_warehouse_db' "
                    + "AND TABLE_NAME = 'barang' AND COLUMN_NAME = 'id_supplier'")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.executeUpdate(
                            "ALTER TABLE barang ADD COLUMN id_supplier INT NULL, "
                            + "ADD CONSTRAINT fk_barang_supplier FOREIGN KEY (id_supplier) "
                            + "REFERENCES supplier(id_supplier) ON DELETE SET NULL");
                    kolomSupplierBaruDitambahkan = true;
                }
            }

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS transaksi ("
                    + "id_transaksi INT AUTO_INCREMENT PRIMARY KEY, "
                    + "id_user INT NOT NULL, "
                    + "id_barang INT NOT NULL, "
                    + "id_supplier INT NULL, "
                    + "jenis ENUM('MASUK', 'KELUAR') NOT NULL, "
                    + "jumlah INT NOT NULL, "
                    + "tanggal DATETIME NOT NULL, "
                    + "keterangan VARCHAR(255) NOT NULL DEFAULT '', "
                    + "FOREIGN KEY (id_user) REFERENCES user(id_user) ON DELETE RESTRICT, "
                    + "FOREIGN KEY (id_barang) REFERENCES barang(id_barang) ON DELETE RESTRICT, "
                    + "FOREIGN KEY (id_supplier) REFERENCES supplier(id_supplier) ON DELETE SET NULL"
                    + ") ENGINE=InnoDB");

            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM user")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.executeUpdate(
                            "INSERT IGNORE INTO user (nama, username, password, role) VALUES "
                            + "('Budi Santoso', 'admin', 'admin123', 'ADMIN'),"
                            + "('Rina Wijaya', 'petugas', 'petugas123', 'PETUGAS')");
                }
            }

            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM supplier")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.executeUpdate(
                            "INSERT INTO supplier (nama_supplier, alamat, no_telp) VALUES "
                            + "('PT Nusantara Logistik', 'Jl. Industri Raya No. 12, Mataram', '0370-621001'),"
                            + "('CV Maju Jaya Abadi', 'Jl. Pejanggik No. 45, Mataram', '0370-633210'),"
                            + "('UD Sumber Makmur', 'Jl. Selaparang No. 88, Cakranegara', '0819-0712-4455')");
                }
            }

            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM barang")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.executeUpdate(
                            "INSERT IGNORE INTO barang (kode_barang, nama_barang, satuan, stok, stok_minimum, id_supplier) VALUES "
                            + "('BRG-001', 'Kertas A4 80gsm', 'Rim', 45, 10, (SELECT id_supplier FROM supplier WHERE nama_supplier = 'CV Maju Jaya Abadi' LIMIT 1)),"
                            + "('BRG-002', 'Kardus Packing 40x30cm', 'Pcs', 80, 20, (SELECT id_supplier FROM supplier WHERE nama_supplier = 'PT Nusantara Logistik' LIMIT 1)),"
                            + "('BRG-003', 'Bubble Wrap Roll 50m', 'Roll', 18, 5, (SELECT id_supplier FROM supplier WHERE nama_supplier = 'PT Nusantara Logistik' LIMIT 1)),"
                            + "('BRG-004', 'Tinta Printer Hitam', 'Botol', 4, 5, (SELECT id_supplier FROM supplier WHERE nama_supplier = 'CV Maju Jaya Abadi' LIMIT 1)),"
                            + "('BRG-005', 'Label Barcode Thermal', 'Roll', 25, 8, (SELECT id_supplier FROM supplier WHERE nama_supplier = 'UD Sumber Makmur' LIMIT 1)),"
                            + "('BRG-006', 'Lakban Bening 48mm', 'Roll', 7, 10, (SELECT id_supplier FROM supplier WHERE nama_supplier = 'UD Sumber Makmur' LIMIT 1))");
                } else if (kolomSupplierBaruDitambahkan) {
                    stmt.executeUpdate(
                            "UPDATE barang SET id_supplier = (SELECT id_supplier FROM supplier WHERE nama_supplier = 'CV Maju Jaya Abadi' LIMIT 1) "
                            + "WHERE id_supplier IS NULL AND kode_barang IN ('BRG-001', 'BRG-004')");
                    stmt.executeUpdate(
                            "UPDATE barang SET id_supplier = (SELECT id_supplier FROM supplier WHERE nama_supplier = 'PT Nusantara Logistik' LIMIT 1) "
                            + "WHERE id_supplier IS NULL AND kode_barang IN ('BRG-002', 'BRG-003')");
                    stmt.executeUpdate(
                            "UPDATE barang SET id_supplier = (SELECT id_supplier FROM supplier WHERE nama_supplier = 'UD Sumber Makmur' LIMIT 1) "
                            + "WHERE id_supplier IS NULL AND kode_barang IN ('BRG-005', 'BRG-006')");
                }
            }

            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }
}
