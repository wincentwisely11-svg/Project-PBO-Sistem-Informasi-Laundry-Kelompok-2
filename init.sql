CREATE SCHEMA IF NOT EXISTS sistemlaundrydb;
SET search_path TO sistemlaundrydb;

#BIKIN TABEL
CREATE TABLE "user" (
    id_user   VARCHAR(20)  NOT NULL PRIMARY KEY,
    nama      VARCHAR(255) NOT NULL,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL
);

CREATE TABLE pelanggan (
    id_pelanggan VARCHAR(20)  NOT NULL PRIMARY KEY,
    nama         VARCHAR(255) NOT NULL,
    no_telepon   VARCHAR(20),
    alamat       VARCHAR(255)
);

CREATE TABLE layanan (
    kode_layanan         VARCHAR(20)   NOT NULL PRIMARY KEY,
    nama_layanan         VARCHAR(255)  NOT NULL,
    tarif                NUMERIC(12,2) NOT NULL,
    satuan               VARCHAR(10)   NOT NULL CHECK (satuan IN ('kg', 'pcs')),
    estimasi_pengerjaan  int
);

CREATE TABLE transaksi (
    id_transaksi VARCHAR(20)   NOT NULL PRIMARY KEY,
    tanggal      DATE          NOT NULL,
    id_pelanggan VARCHAR(20)   NOT NULL,
    id_user      VARCHAR(20)   NOT NULL,
    total_bayar  NUMERIC(12,2) DEFAULT 0,
    status_bayar VARCHAR(10)   DEFAULT 'Belum' CHECK (status_bayar IN ('Lunas', 'Belum')),
    CONSTRAINT fk_transaksi_pelanggan FOREIGN KEY (id_pelanggan) REFERENCES pelanggan (id_pelanggan),
    CONSTRAINT fk_transaksi_user FOREIGN KEY (id_user) REFERENCES "user" (id_user)
);

CREATE TABLE detail_transaksi (
    id_detail    VARCHAR(20)   NOT NULL PRIMARY KEY,
    id_transaksi VARCHAR(20)   NOT NULL,
    kode_layanan VARCHAR(20)   NOT NULL,
    jumlah       NUMERIC(10,2) NOT NULL,
    harga_satuan NUMERIC(12,2) NOT NULL,
    subtotal     NUMERIC(12,2) NOT NULL,
    CONSTRAINT fk_detail_transaksi FOREIGN KEY (id_transaksi) REFERENCES transaksi (id_transaksi),
    CONSTRAINT fk_detail_layanan FOREIGN KEY (kode_layanan) REFERENCES layanan (kode_layanan)
);

#INSERT DATA
INSERT INTO "user" (id_user, nama, username, password) VALUES
    ('USR001', 'Admin Laundry', 'admin', 'admin123'),
    ('USR002', 'Budi Santoso', 'budi', 'budi123'),
    ('USR003', 'Citra Lestari', 'citra', 'citra123'),
    ('USR004', 'Dedi Kurniawan', 'dedi', 'dedi123'),
    ('USR005', 'Eka Putri', 'eka', 'eka123'),
    ('USR006', 'Fajar Nugroho', 'fajar', 'fajar123'),
    ('USR007', 'Gita Maharani', 'gita', 'gita123'),
    ('USR008', 'Hendra Wijaya', 'hendra', 'hendra123'),
    ('USR009', 'Indah Permata', 'indah', 'indah123'),
    ('USR010', 'Joko Susilo', 'joko', 'joko123'),
    ('USR011', 'Kartika Dewi', 'kartika', 'kartika123'),
    ('USR012', 'Lukman Hakim', 'lukman', 'lukman123'),
    ('USR013', 'Mega Anggraini', 'mega', 'mega123'),
    ('USR014', 'Nanda Saputra', 'nanda', 'nanda123'),
    ('USR015', 'Olivia Tan', 'olivia', 'olivia123');

INSERT INTO pelanggan (id_pelanggan, nama, no_telepon, alamat) VALUES
    ('PLG001', 'Siti Aminah', '081234567890', 'Jl. Merdeka No. 10'),
    ('PLG002', 'Andi Pratama', '082345678901', 'Jl. Sudirman No. 25'),
    ('PLG003', 'Rina Marlina', '081311223344', 'Jl. Gatot Subroto No. 12'),
    ('PLG004', 'Bayu Aditya', '081322334455', 'Jl. Iskandar Muda No. 8'),
    ('PLG005', 'Dewi Sartika', '081233445566', 'Jl. Sisingamangaraja No. 45'),
    ('PLG006', 'Eko Prasetyo', '082144556677', 'Jl. Gajah Mada No. 3'),
    ('PLG007', 'Fitri Handayani', '081255667788', 'Jl. Diponegoro No. 19'),
    ('PLG008', 'Galih Ramadhan', '081366778899', 'Jl. Imam Bonjol No. 27'),
    ('PLG009', 'Hana Safitri', '082277889900', 'Jl. Katamso No. 6'),
    ('PLG010', 'Irfan Maulana', '081388990011', 'Jl. Setia Budi No. 14'),
    ('PLG011', 'Juwita Sari', '082299001122', 'Jl. Ringroad No. 52'),
    ('PLG012', 'Kevin Tanoto', '081300112233', 'Jl. Asia No. 77'),
    ('PLG013', 'Lia Permatasari', '082211223344', 'Jl. Thamrin No. 9'),
    ('PLG014', 'Michael Sihombing', '081322110099', 'Jl. Pancing No. 21'),
    ('PLG015', 'Novita Hutapea', '081233221100', 'Jl. Mongonsidi No. 16');

INSERT INTO layanan (kode_layanan, nama_layanan, tarif, satuan, estimasi_pengerjaan) VALUES
    ('L01', 'Cuci Setrika', 7000, 'kg', 2),
    ('L02', 'Cuci Selimut', 20000, 'pcs', 3),
    ('L03', 'Cuci Kering', 5000, 'kg', 2),
    ('L04', 'Setrika Saja', 4000, 'kg', 1),
    ('L05', 'Cuci Setrika Express', 12000, 'kg', 1),
    ('L06', 'Cuci Bedcover', 30000, 'pcs', 3),
    ('L07', 'Cuci Sepatu', 25000, 'pcs', 3),
    ('L08', 'Cuci Jas', 35000, 'pcs', 3),
    ('L09', 'Cuci Gorden', 15000, 'kg', 3),
    ('L10', 'Cuci Boneka', 18000, 'pcs', 2),
    ('L11', 'Cuci Karpet', 40000, 'pcs', 4),
    ('L12', 'Dry Cleaning', 30000, 'pcs', 3),
    ('L13', 'Cuci Jaket', 22000, 'pcs', 2),
    ('L14', 'Cuci Kemeja Satuan', 8000, 'pcs', 1),
    ('L15', 'Laundry Kiloan Reguler', 6000, 'kg', 3);

INSERT INTO transaksi (id_transaksi, tanggal, id_pelanggan, id_user, total_bayar, status_bayar) VALUES
    ('TRX001', '2026-10-30', 'PLG001', 'USR001', 24500, 'Lunas'),
    ('TRX002', '2026-10-31', 'PLG002', 'USR002', 20000, 'Belum'),
    ('TRX003', '2026-11-02', 'PLG003', 'USR003', 20000, 'Lunas'),
    ('TRX004', '2026-11-03', 'PLG004', 'USR004', 30000, 'Lunas'),
    ('TRX005', '2026-11-05', 'PLG005', 'USR005', 30000, 'Belum'),
    ('TRX006', '2026-11-07', 'PLG006', 'USR006', 50000, 'Lunas'),
    ('TRX007', '2026-11-09', 'PLG007', 'USR007', 20000, 'Lunas'),
    ('TRX008', '2026-11-12', 'PLG008', 'USR008', 35000, 'Belum'),
    ('TRX009', '2026-11-15', 'PLG009', 'USR009', 36000, 'Lunas'),
    ('TRX010', '2026-11-18', 'PLG010', 'USR010', 54000, 'Lunas'),
    ('TRX011', '2026-11-22', 'PLG011', 'USR011', 44000, 'Belum'),
    ('TRX012', '2026-11-26', 'PLG012', 'USR012', 40000, 'Lunas'),
    ('TRX013', '2026-12-01', 'PLG013', 'USR013', 60000, 'Lunas'),
    ('TRX014', '2026-12-04', 'PLG014', 'USR014', 52500, 'Belum'),
    ('TRX015', '2026-12-07', 'PLG015', 'USR015', 40000, 'Lunas');

INSERT INTO detail_transaksi (id_detail, id_transaksi, kode_layanan, jumlah, harga_satuan, subtotal) VALUES
    ('DTL001', 'TRX001', 'L01', 3.5, 7000, 24500),
    ('DTL002', 'TRX002', 'L02', 1, 20000, 20000),
    ('DTL003', 'TRX003', 'L03', 4, 5000, 20000),
    ('DTL004', 'TRX004', 'L05', 2.5, 12000, 30000),
    ('DTL005', 'TRX005', 'L06', 1, 30000, 30000),
    ('DTL006', 'TRX006', 'L07', 2, 25000, 50000),
    ('DTL007', 'TRX007', 'L04', 5, 4000, 20000),
    ('DTL008', 'TRX008', 'L08', 1, 35000, 35000),
    ('DTL009', 'TRX009', 'L15', 6, 6000, 36000),
    ('DTL010', 'TRX010', 'L10', 3, 18000, 54000),
    ('DTL011', 'TRX011', 'L13', 2, 22000, 44000),
    ('DTL012', 'TRX012', 'L14', 5, 8000, 40000),
    ('DTL013', 'TRX013', 'L12', 2, 30000, 60000),
    ('DTL014', 'TRX014', 'L09', 3.5, 15000, 52500),
    ('DTL015', 'TRX015', 'L11', 1, 40000, 40000);