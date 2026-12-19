-- OPSIONAL: aplikasi sudah membuat database & tabel otomatis.
-- Jalankan file ini hanya jika ingin membuatnya manual lewat phpMyAdmin.

CREATE DATABASE IF NOT EXISTS db_rental;
USE db_rental;

CREATE TABLE IF NOT EXISTS kendaraan (
    id INT PRIMARY KEY AUTO_INCREMENT,
    plat_nomor VARCHAR(15) NOT NULL UNIQUE,
    merk VARCHAR(60) NOT NULL,
    jenis VARCHAR(20) NOT NULL,
    tarif_per_hari DOUBLE NOT NULL
);

-- Data contoh (opsional)
INSERT INTO kendaraan (plat_nomor, merk, jenis, tarif_per_hari) VALUES
('DR 1234 AB', 'Toyota Avanza', 'Mobil', 350000),
('DR 5678 CD', 'Honda Beat', 'Motor', 80000),
('DR 9012 EF', 'Hiace Commuter', 'Bus', 900000);
