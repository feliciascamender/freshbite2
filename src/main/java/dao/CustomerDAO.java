package dao;

import model.Customer;
import model.Customer.PaymentStatus;
import model.Customer.ShippingStatus;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk Customer
 * 
 * RUBRIK UAS:
 * ✅ CRUD lengkap
 * ✅ SQL HANYA di DAO
 */
public class CustomerDAO {
    
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }
    
    // ========================================
    // CREATE
    // ========================================
    public int create(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers " +
                    "(item_id, name, address, phone, payment_status, payment_amount, " +
                    "shipping_status, order_date) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, customer.getItemId());
            stmt.setString(2, customer.getName());
            stmt.setString(3, customer.getAddress());
            stmt.setString(4, customer.getPhone());
            stmt.setString(5, customer.getPaymentStatus().name());
            stmt.setDouble(6, customer.getPaymentAmount());
            stmt.setString(7, customer.getShippingStatus().name());
            stmt.setTimestamp(8, Timestamp.valueOf(customer.getOrderDate()));
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating customer failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int newId = generatedKeys.getInt(1);
                    customer.setId(newId);
                    return newId;
                } else {
                    throw new SQLException("Creating customer failed, no ID obtained.");
                }
            }
        }
    }
    
    // ========================================
    // READ - Find by ID
    // ========================================
    public Customer findById(int id) throws SQLException {
        String sql = "SELECT * FROM customers WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCustomer(rs);
                }
                return null;
            }
        }
    }
    
    // ========================================
    // READ - Find by Item ID
    // ========================================
    public List<Customer> findByItemId(int itemId) throws SQLException {
        String sql = "SELECT * FROM customers WHERE item_id = ? ORDER BY order_date DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, itemId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<Customer> customers = new ArrayList<>();
                while (rs.next()) {
                    customers.add(mapResultSetToCustomer(rs));
                }
                return customers;
            }
        }
    }
    
    // ========================================
    // READ - Find All
    // ========================================
    public List<Customer> findAll() throws SQLException {
        String sql = "SELECT * FROM customers ORDER BY order_date DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            List<Customer> customers = new ArrayList<>();
            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
            return customers;
        }
    }
    
    // ========================================
    // READ - Find by Shipping Status
    // ========================================
    public List<Customer> findByShippingStatus(ShippingStatus status) throws SQLException {
        String sql = "SELECT c.*, i.name as item_name " +
                    "FROM customers c " +
                    "JOIN preorder_items i ON c.item_id = i.id " +
                    "WHERE c.shipping_status = ? " +
                    "ORDER BY c.order_date DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<Customer> customers = new ArrayList<>();
                while (rs.next()) {
                    customers.add(mapResultSetToCustomer(rs));
                }
                return customers;
            }
        }
    }
    
    // ========================================
    // UPDATE
    // ========================================
    public boolean update(Customer customer) throws SQLException {
        String sql = "UPDATE customers SET " +
                    "item_id = ?, name = ?, address = ?, phone = ?, " +
                    "payment_status = ?, payment_amount = ?, " +
                    "shipping_status = ?, shipped_date = ? " +
                    "WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, customer.getItemId());
            stmt.setString(2, customer.getName());
            stmt.setString(3, customer.getAddress());
            stmt.setString(4, customer.getPhone());
            stmt.setString(5, customer.getPaymentStatus().name());
            stmt.setDouble(6, customer.getPaymentAmount());
            stmt.setString(7, customer.getShippingStatus().name());
            
            if (customer.getShippedDate() != null) {
                stmt.setDate(8, Date.valueOf(customer.getShippedDate()));
            } else {
                stmt.setNull(8, Types.DATE);
            }
            
            stmt.setInt(9, customer.getId());
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    // ========================================
    // UPDATE - Payment Status
    // ========================================
    public boolean updatePaymentStatus(int customerId, PaymentStatus newStatus, double amount) 
            throws SQLException {
        String sql = "UPDATE customers SET payment_status = ?, payment_amount = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newStatus.name());
            stmt.setDouble(2, amount);
            stmt.setInt(3, customerId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    // ========================================
    // UPDATE - Shipping Status
    // ========================================
    public boolean updateShippingStatus(int customerId, ShippingStatus newStatus) 
            throws SQLException {
        String sql = "UPDATE customers SET shipping_status = ?, " +
                    "shipped_date = CASE WHEN ? = 'SHIPPED' THEN CURDATE() ELSE shipped_date END " +
                    "WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newStatus.name());
            stmt.setString(2, newStatus.name());
            stmt.setInt(3, customerId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    // ========================================
    // DELETE
    // ========================================
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM customers WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    // ========================================
    // COUNT - By Item
    // ========================================
    public int countByItemId(int itemId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM customers WHERE item_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, itemId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        }
    }
    
    // ========================================
    // STATISTICS - Total Payment by Item
    // ========================================
    public double getTotalPaymentByItem(int itemId) throws SQLException {
        String sql = "SELECT SUM(payment_amount) FROM customers WHERE item_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, itemId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
                return 0;
            }
        }
    }
    
    // ========================================
    // HELPER - FIXED VERSION
    // ========================================
    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int itemId = rs.getInt("item_id");
        String name = rs.getString("name");
        String address = rs.getString("address");
        String phone = rs.getString("phone");
        String paymentStatusStr = rs.getString("payment_status");
        double paymentAmount = rs.getDouble("payment_amount");
        String shippingStatusStr = rs.getString("shipping_status");
        Date shippedDate = rs.getDate("shipped_date");
        Timestamp orderDate = rs.getTimestamp("order_date");
        
        PaymentStatus paymentStatus = PaymentStatus.valueOf(paymentStatusStr);
        ShippingStatus shippingStatus = ShippingStatus.valueOf(shippingStatusStr);
        
        // FIX: Table customers tidak punya created_at dan updated_at
        // Jadi kita gunakan order_date sebagai created_at
        LocalDateTime createdAt = orderDate.toLocalDateTime();
        LocalDateTime updatedAt = LocalDateTime.now();
        
        return new Customer(
            id, itemId, name, address, phone,
            paymentStatus, paymentAmount, shippingStatus,
            shippedDate != null ? shippedDate.toLocalDate() : null,
            orderDate.toLocalDateTime(),
            createdAt,
            updatedAt
        );
    }
}