CREATE DATABASE IF NOT EXISTS db_laundry;
USE db_laundry;

CREATE TABLE user (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    no_hp VARCHAR(20),
    alamat TEXT,
    role ENUM('pelanggan', 'kasir', 'admin') NOT NULL
);

CREATE TABLE layanan (
    id_layanan INT AUTO_INCREMENT PRIMARY KEY,
    nama_layanan VARCHAR(100) NOT NULL,
    deskripsi TEXT,
    harga DECIMAL(10, 2) NOT NULL,
    satuan VARCHAR(20) NOT NULL
);

CREATE TABLE transaksi (
    id_transaksi INT AUTO_INCREMENT PRIMARY KEY,
    id_user INT NOT NULL,
    tanggal_masuk DATETIME DEFAULT CURRENT_TIMESTAMP,
    tanggal_selesai DATETIME NULL,
    berat DECIMAL(5, 2) DEFAULT 0,
    status_cucian VARCHAR(50) DEFAULT 'Diterima',
    total_harga DECIMAL(10, 2) DEFAULT 0,
    FOREIGN KEY (id_user) REFERENCES user(id_user)
);

CREATE TABLE detail_transaksi (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi INT NOT NULL,
    id_layanan INT NOT NULL,
    harga DECIMAL(10, 2) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi) ON DELETE CASCADE,
    FOREIGN KEY (id_layanan) REFERENCES layanan(id_layanan)
);

CREATE TABLE nota (
    id_nota INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi INT UNIQUE NOT NULL,
    nomor_nota VARCHAR(50) UNIQUE NOT NULL,
    tanggal_cetak DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi) ON DELETE CASCADE
);

CREATE TABLE riwayat_status (
    id_riwayat INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi INT NOT NULL,
    id_user INT NOT NULL,
    status VARCHAR(50) NOT NULL,
    keterangan VARCHAR(255),
    tanggal_update DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi) ON DELETE CASCADE,
    FOREIGN KEY (id_user) REFERENCES user(id_user)
);

INSERT INTO user (nama, email, password, no_hp, alamat, role) VALUES
('Admin Utama', 'admin@laundry.com', '123456', '081234567890', 'Kantor Pusat', 'admin'),
('Siti Rahma', 'kasir@laundry.com', '123456', '081234567891', 'Outlet Utama', 'kasir'),
('Budi Santoso', 'budi@gmail.com', '123456', '081234567892', 'Jl. Merdeka No. 12', 'pelanggan');

INSERT INTO layanan (nama_layanan, deskripsi, harga, satuan) VALUES
('Cuci Komplit Reguler', 'Cuci, kering, setrika (2 hari)', 7000, 'kg'),
('Cuci Express 1 Hari', 'Selesai dalam 24 jam', 12000, 'kg'),
('Cuci Bedcover', 'Pencucian selimut & bedcover', 25000, 'pcs');
