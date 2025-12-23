package dao;

import model.Variant;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk Variant (FIXED)
 */
public class VariantDAO {
    
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }
    
    // ========================================
    // CREATE
    // ========================================
    public int create(Variant variant) throws SQLException {
        String sql = "INSERT INTO variants (item_id, customer_id, variant_name, quantity) " +
                    "VALUES (?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, variant.getItemId());
            stmt.setInt(2, variant.getCustomerId());
            stmt.setString(3, variant.getVariantName());
            stmt.setInt(4, variant.getQuantity());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating variant failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int newId = generatedKeys.getInt(1);
                    variant.setId(newId);
                    return newId;
                } else {
                    throw new SQLException("Creating variant failed, no ID obtained.");
                }
            }
        }
    }
    
    // ========================================
    // READ - Find by ID
    // ========================================
    public Variant findById(int id) throws SQLException {
        String sql = "SELECT * FROM variants WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToVariant(rs);
                }
                return null;
            }
        }
    }
    
    // ========================================
    // READ - Find by Item ID
    // ========================================
    public List<Variant> findByItemId(int itemId) throws SQLException {
        String sql = "SELECT v.*, c.name as customer_name " +
                    "FROM variants v " +
                    "JOIN customers c ON v.customer_id = c.id " +
                    "WHERE v.item_id = ? " +
                    "ORDER BY v.variant_name";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, itemId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<Variant> variants = new ArrayList<>();
                while (rs.next()) {
                    variants.add(mapResultSetToVariant(rs));
                }
                return variants;
            }
        }
    }
    
    // ========================================
    // READ - Find by Customer ID
    // ========================================
    public List<Variant> findByCustomerId(int customerId) throws SQLException {
        String sql = "SELECT * FROM variants WHERE customer_id = ? ORDER BY variant_name";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, customerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<Variant> variants = new ArrayList<>();
                while (rs.next()) {
                    variants.add(mapResultSetToVariant(rs));
                }
                return variants;
            }
        }
    }
    
    // ========================================
    // READ - Find All
    // ========================================
    public List<Variant> findAll() throws SQLException {
        String sql = "SELECT * FROM variants ORDER BY item_id, variant_name";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            List<Variant> variants = new ArrayList<>();
            while (rs.next()) {
                variants.add(mapResultSetToVariant(rs));
            }
            return variants;
        }
    }
    
    // ========================================
    // UPDATE
    // ========================================
    public boolean update(Variant variant) throws SQLException {
        String sql = "UPDATE variants SET " +
                    "item_id = ?, customer_id = ?, variant_name = ?, quantity = ? " +
                    "WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, variant.getItemId());
            stmt.setInt(2, variant.getCustomerId());
            stmt.setString(3, variant.getVariantName());
            stmt.setInt(4, variant.getQuantity());
            stmt.setInt(5, variant.getId());
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    // ========================================
    // UPDATE - Quantity only
    // ========================================
    public boolean updateQuantity(int variantId, int newQuantity) throws SQLException {
        String sql = "UPDATE variants SET quantity = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, newQuantity);
            stmt.setInt(2, variantId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    // ========================================
    // DELETE
    // ========================================
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM variants WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    // ========================================
    // DELETE - By Customer ID
    // ========================================
    public boolean deleteByCustomerId(int customerId) throws SQLException {
        String sql = "DELETE FROM variants WHERE customer_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, customerId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    // ========================================
    // STATISTICS - Total Quantity by Item
    // ========================================
    public int getTotalQuantityByItem(int itemId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM variants WHERE item_id = ?";
        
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
    // STATISTICS - Group by Variant Name
    // ========================================
    public List<VariantSummary> getVariantSummaryByItem(int itemId) throws SQLException {
        String sql = "SELECT variant_name, SUM(quantity) as total_quantity, COUNT(*) as order_count " +
                    "FROM variants " +
                    "WHERE item_id = ? " +
                    "GROUP BY variant_name " +
                    "ORDER BY total_quantity DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, itemId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<VariantSummary> summaries = new ArrayList<>();
                while (rs.next()) {
                    VariantSummary summary = new VariantSummary();
                    summary.variantName = rs.getString("variant_name");
                    summary.totalQuantity = rs.getInt("total_quantity");
                    summary.orderCount = rs.getInt("order_count");
                    summaries.add(summary);
                }
                return summaries;
            }
        }
    }
    
    // ========================================
    // HELPER - FIXED VERSION
    // ========================================
    private Variant mapResultSetToVariant(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int itemId = rs.getInt("item_id");
        int customerId = rs.getInt("customer_id");
        String variantName = rs.getString("variant_name");
        int quantity = rs.getInt("quantity");
        
        // Get timestamps if they exist (from new schema)
        LocalDateTime createdAt;
        LocalDateTime updatedAt;
        
        try {
            Timestamp createdTimestamp = rs.getTimestamp("created_at");
            Timestamp updatedTimestamp = rs.getTimestamp("updated_at");
            createdAt = createdTimestamp != null ? createdTimestamp.toLocalDateTime() : LocalDateTime.now();
            updatedAt = updatedTimestamp != null ? updatedTimestamp.toLocalDateTime() : LocalDateTime.now();
        } catch (SQLException e) {
            // If columns don't exist, use current time
            createdAt = LocalDateTime.now();
            updatedAt = LocalDateTime.now();
        }
        
        return new Variant(id, itemId, customerId, variantName, quantity, createdAt, updatedAt);
    }
    
    // ========================================
    // INNER CLASS untuk Summary
    // ========================================
    public static class VariantSummary {
        public String variantName;
        public int totalQuantity;
        public int orderCount;
        
        @Override
        public String toString() {
            return String.format("%s: %d items (%d orders)", 
                               variantName, totalQuantity, orderCount);
        }
    }
}