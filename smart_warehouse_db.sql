CREATE DATABASE IF NOT EXISTS smart_warehouse_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smart_warehouse_db;

-- Tabel 1: User (Admin Gudang & Petugas Gudang)
CREATE TABLE IF NOT EXISTS user (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'PETUGAS') NOT NULL
) ENGINE=InnoDB;

-- Tabel 2: Supplier
CREATE TABLE IF NOT EXISTS supplier (
    id_supplier INT AUTO_INCREMENT PRIMARY KEY,
    nama_supplier VARCHAR(120) NOT NULL,
    alamat VARCHAR(200) NOT NULL,
    no_telp VARCHAR(30) NOT NULL
) ENGINE=InnoDB;

-- Tabel 3: Barang
CREATE TABLE IF NOT EXISTS barang (
    id_barang INT AUTO_INCREMENT PRIMARY KEY,
    kode_barang VARCHAR(30) NOT NULL UNIQUE,
    nama_barang VARCHAR(120) NOT NULL,
    satuan VARCHAR(30) NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    stok_minimum INT NOT NULL DEFAULT 5,
    id_supplier INT NULL,
    FOREIGN KEY (id_supplier) REFERENCES supplier(id_supplier) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Tabel 4: Transaksi (Barang Masuk dari Supplier & Barang Keluar)
CREATE TABLE IF NOT EXISTS transaksi (
    id_transaksi INT AUTO_INCREMENT PRIMARY KEY,
    id_user INT NOT NULL,
    id_barang INT NOT NULL,
    id_supplier INT NULL,
    jenis ENUM('MASUK', 'KELUAR') NOT NULL,
    jumlah INT NOT NULL,
    tanggal DATETIME NOT NULL,
    keterangan VARCHAR(255) NOT NULL DEFAULT '',
    FOREIGN KEY (id_user) REFERENCES user(id_user) ON DELETE RESTRICT,
    FOREIGN KEY (id_barang) REFERENCES barang(id_barang) ON DELETE RESTRICT,
    FOREIGN KEY (id_supplier) REFERENCES supplier(id_supplier) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Data awal akun login
INSERT IGNORE INTO user (nama, username, password, role) VALUES
('Budi Santoso', 'admin',   'admin123',   'ADMIN'),
('Rina Wijaya',  'petugas', 'petugas123', 'PETUGAS');

-- Data awal supplier
INSERT INTO supplier (nama_supplier, alamat, no_telp)
SELECT * FROM (SELECT 'PT Nusantara Logistik' AS nama_supplier, 'Jl. Industri Raya No. 12, Mataram' AS alamat, '0370-621001' AS no_telp) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM supplier WHERE nama_supplier = 'PT Nusantara Logistik');

INSERT INTO supplier (nama_supplier, alamat, no_telp)
SELECT * FROM (SELECT 'CV Maju Jaya Abadi', 'Jl. Pejanggik No. 45, Mataram', '0370-633210') AS tmp
WHERE NOT EXISTS (SELECT 1 FROM supplier WHERE nama_supplier = 'CV Maju Jaya Abadi');

INSERT INTO supplier (nama_supplier, alamat, no_telp)
SELECT * FROM (SELECT 'UD Sumber Makmur', 'Jl. Selaparang No. 88, Cakranegara', '0819-0712-4455') AS tmp
WHERE NOT EXISTS (SELECT 1 FROM supplier WHERE nama_supplier = 'UD Sumber Makmur');

-- Data awal barang (sebagian sengaja di bawah/sama dengan stok_minimum untuk demo StokMonitorThread)
INSERT IGNORE INTO barang (kode_barang, nama_barang, satuan, stok, stok_minimum, id_supplier) VALUES
('BRG-001', 'Kertas A4 80gsm',         'Rim',  45, 10, (SELECT id_supplier FROM supplier WHERE nama_supplier = 'CV Maju Jaya Abadi' LIMIT 1)),
('BRG-002', 'Kardus Packing 40x30cm',  'Pcs',  80, 20, (SELECT id_supplier FROM supplier WHERE nama_supplier = 'PT Nusantara Logistik' LIMIT 1)),
('BRG-003', 'Bubble Wrap Roll 50m',    'Roll', 18,  5, (SELECT id_supplier FROM supplier WHERE nama_supplier = 'PT Nusantara Logistik' LIMIT 1)),
('BRG-004', 'Tinta Printer Hitam',     'Botol', 4,  5, (SELECT id_supplier FROM supplier WHERE nama_supplier = 'CV Maju Jaya Abadi' LIMIT 1)),
('BRG-005', 'Label Barcode Thermal',   'Roll', 25,  8, (SELECT id_supplier FROM supplier WHERE nama_supplier = 'UD Sumber Makmur' LIMIT 1)),
('BRG-006', 'Lakban Bening 48mm',      'Roll',  7, 10, (SELECT id_supplier FROM supplier WHERE nama_supplier = 'UD Sumber Makmur' LIMIT 1));
