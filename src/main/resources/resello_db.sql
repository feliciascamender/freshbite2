-- =====================================================
-- RESELLO - DATABASE SCHEMA
-- Sistem Manajemen Pre-Order Reseller Internasional
-- =====================================================

DROP DATABASE IF EXISTS resello_db;
CREATE DATABASE resello_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE resello_db;

-- =====================================================
-- TABLE: preorder_items
-- Menyimpan data barang pre-order
-- =====================================================
CREATE TABLE preorder_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    country VARCHAR(100) NOT NULL COMMENT 'Negara asal barang',
    store_name VARCHAR(255) NOT NULL COMMENT 'Nama toko asal',
    open_date DATE NOT NULL COMMENT 'Tanggal buka pre-order',
    close_date DATE NOT NULL COMMENT 'Tanggal tutup pre-order',
    status ENUM('PRE_ORDER', 'READY', 'SHIPPED', 'CLOSED') DEFAULT 'PRE_ORDER',
    purchase_price DECIMAL(15,2) DEFAULT 0 COMMENT 'Harga beli dari luar negeri',
    selling_price DECIMAL(15,2) DEFAULT 0 COMMENT 'Harga jual ke customer',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_close_date (close_date),
    INDEX idx_status (status)
) ENGINE=InnoDB;

-- =====================================================
-- TABLE: customers
-- Menyimpan data customer yang memesan
-- =====================================================
CREATE TABLE customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT NOT NULL,
    name VARCHAR(255) NOT NULL,
    address TEXT NOT NULL,
    phone VARCHAR(20),
    payment_status ENUM('DP', 'LUNAS') DEFAULT 'DP',
    payment_amount DECIMAL(15,2) DEFAULT 0,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    shipping_status ENUM('NOT_SHIPPED', 'READY_TO_SHIP', 'SHIPPED') DEFAULT 'NOT_SHIPPED',
    shipped_date DATE NULL,
    
    FOREIGN KEY (item_id) REFERENCES preorder_items(id) ON DELETE CASCADE,
    INDEX idx_item_id (item_id),
    INDEX idx_shipping_status (shipping_status)
) ENGINE=InnoDB;

-- =====================================================
-- TABLE: variants
-- Menyimpan varian barang (size, warna, tipe)
-- =====================================================
CREATE TABLE variants (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT NOT NULL,
    customer_id INT NOT NULL,
    variant_name VARCHAR(100) NOT NULL COMMENT 'Contoh: Size L, Color Red',
    quantity INT NOT NULL DEFAULT 1,
    
    FOREIGN KEY (item_id) REFERENCES preorder_items(id) ON DELETE CASCADE,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    INDEX idx_item_id (item_id),
    INDEX idx_customer_id (customer_id)
) ENGINE=InnoDB;

-- =====================================================
-- SAMPLE DATA
-- =====================================================

-- Insert barang pre-order
INSERT INTO preorder_items (name, country, store_name, open_date, close_date, status, purchase_price, selling_price) VALUES
('BTS Map of the Soul Photobook', 'Korea Selatan', 'Weverse Shop', '2025-01-10', '2025-01-20', 'PRE_ORDER', 450000, 650000),
('Seventeen Official Lightstick V3', 'Korea Selatan', 'Carat Bong Store', '2025-01-15', '2025-01-30', 'PRE_ORDER', 800000, 1100000),
('Demon Slayer Figure Set', 'Jepang', 'Animate Tokyo', '2025-01-05', '2025-01-18', 'READY', 1200000, 1600000),
('Blackpink Born Pink Album', 'Korea Selatan', 'YG Select', '2024-12-20', '2025-01-10', 'SHIPPED', 350000, 550000),
('Jujutsu Kaisen Art Book', 'Jepang', 'Jump Shop', '2025-01-12', '2025-01-25', 'PRE_ORDER', 600000, 850000);

-- Insert customers untuk item pertama (BTS Photobook)
INSERT INTO customers (item_id, name, address, phone, payment_status, payment_amount, shipping_status) VALUES
(1, 'Siti Nurhaliza', 'Jl. Sudirman No. 123, Jakarta', '081234567890', 'DP', 300000, 'NOT_SHIPPED'),
(1, 'Andi Wijaya', 'Jl. Gatot Subroto No. 45, Bandung', '081298765432', 'LUNAS', 650000, 'NOT_SHIPPED'),
(1, 'Putri Amanda', 'Jl. Ahmad Yani No. 67, Surabaya', '081223344556', 'DP', 300000, 'NOT_SHIPPED');

-- Insert customers untuk item kedua (Seventeen Lightstick)
INSERT INTO customers (item_id, name, address, phone, payment_status, payment_amount, shipping_status) VALUES
(2, 'Dimas Prasetyo', 'Jl. Diponegoro No. 89, Semarang', '081267890123', 'LUNAS', 1100000, 'NOT_SHIPPED'),
(2, 'Rina Kusuma', 'Jl. Pemuda No. 12, Yogyakarta', '081245678901', 'DP', 500000, 'NOT_SHIPPED');

-- Insert customers untuk item ketiga (Demon Slayer - READY)
INSERT INTO customers (item_id, name, address, phone, payment_status, payment_amount, shipping_status) VALUES
(3, 'Budi Santoso', 'Jl. Merdeka No. 34, Malang', '081256789012', 'LUNAS', 1600000, 'READY_TO_SHIP'),
(3, 'Maya Sari', 'Jl. Pahlawan No. 56, Denpasar', '081278901234', 'LUNAS', 1600000, 'READY_TO_SHIP');

-- Insert customers untuk item keempat (Blackpink - SHIPPED)
INSERT INTO customers (item_id, name, address, phone, payment_status, payment_amount, shipping_status, shipped_date) VALUES
(4, 'Eko Prasetya', 'Jl. Veteran No. 78, Medan', '081289012345', 'LUNAS', 550000, 'SHIPPED', '2025-01-12'),
(4, 'Dewi Lestari', 'Jl. Pancasila No. 90, Makassar', '081290123456', 'LUNAS', 550000, 'SHIPPED', '2025-01-12');

-- Insert variants untuk customers
INSERT INTO variants (item_id, customer_id, variant_name, quantity) VALUES
-- BTS Photobook variants
(1, 1, 'Standard Edition', 1),
(1, 2, 'Deluxe Edition', 1),
(1, 3, 'Standard Edition', 2),

-- Seventeen Lightstick variants
(2, 4, 'Official Version', 1),
(2, 5, 'Official Version', 1),

-- Demon Slayer variants
(3, 6, 'Tanjiro Set', 1),
(3, 7, 'Nezuko Set', 1),

-- Blackpink variants
(4, 8, 'Jennie Version', 1),
(4, 9, 'Lisa Version', 1);

-- =====================================================
-- VIEWS untuk keperluan reporting
-- =====================================================

-- View: Item dengan total customer dan total order
CREATE VIEW v_item_summary AS
SELECT 
    i.id,
    i.name,
    i.country,
    i.store_name,
    i.open_date,
    i.close_date,
    i.status,
    COUNT(DISTINCT c.id) as total_customers,
    COALESCE(SUM(v.quantity), 0) as total_quantity,
    COALESCE(SUM(c.payment_amount), 0) as total_revenue
FROM preorder_items i
LEFT JOIN customers c ON i.id = c.item_id
LEFT JOIN variants v ON c.id = v.customer_id
GROUP BY i.id;

-- View: Customer dengan detail variant
CREATE VIEW v_customer_details AS
SELECT 
    c.id as customer_id,
    c.name as customer_name,
    c.address,
    c.phone,
    c.payment_status,
    c.payment_amount,
    c.shipping_status,
    i.name as item_name,
    i.country,
    v.variant_name,
    v.quantity
FROM customers c
JOIN preorder_items i ON c.item_id = i.id
LEFT JOIN variants v ON c.id = v.customer_id;

-- =====================================================
-- STORED PROCEDURES (Optional - untuk nilai tambah)
-- =====================================================

DELIMITER $$

-- Procedure: Update status item ke READY
CREATE PROCEDURE sp_mark_item_ready(IN p_item_id INT)
BEGIN
    UPDATE preorder_items 
    SET status = 'READY' 
    WHERE id = p_item_id;
    
    -- Update shipping status customer menjadi READY_TO_SHIP
    UPDATE customers 
    SET shipping_status = 'READY_TO_SHIP' 
    WHERE item_id = p_item_id AND payment_status = 'LUNAS';
END$$

-- Procedure: Ship customer order
CREATE PROCEDURE sp_ship_order(IN p_customer_id INT)
BEGIN
    UPDATE customers 
    SET shipping_status = 'SHIPPED',
        shipped_date = CURDATE()
    WHERE id = p_customer_id;
END$$

DELIMITER ;

-- =====================================================
-- TRIGGER (Optional - untuk audit trail)
-- =====================================================

DELIMITER $$

CREATE TRIGGER trg_check_close_date
BEFORE INSERT ON preorder_items
FOR EACH ROW
BEGIN
    IF NEW.close_date <= NEW.open_date THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'Close date harus lebih besar dari open date';
    END IF;
END$$

DELIMITER ;

-- =====================================================
-- INDEXES untuk optimasi query
-- =====================================================

-- Index untuk sorting dashboard by close date
CREATE INDEX idx_dashboard_sort ON preorder_items(close_date, status);

-- Index untuk filter by status
CREATE INDEX idx_item_status_ready ON preorder_items(status) WHERE status = 'READY';

-- =====================================================
-- GRANTED PRIVILEGES (untuk user aplikasi)
-- =====================================================

-- CREATE USER 'resello_user'@'localhost' IDENTIFIED BY 'resello2025!';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON resello_db.* TO 'resello_user'@'localhost';
-- FLUSH PRIVILEGES;

-- =====================================================
-- END OF SCHEMA
-- =====================================================