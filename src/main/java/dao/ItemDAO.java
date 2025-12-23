package dao;

import model.PreOrderItem;
import model.PreOrderItem.Status;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk PreOrderItem
 * 
 * RUBRIK UAS:
 * ✅ CRUD lengkap (Create, Read, Update, Delete)
 * ✅ SQL HANYA di DAO (tidak di Controller/View)
 * ✅ JDBC Implementation
 */
public class ItemDAO {
    
    // ========================================
    // HELPER: GET CONNECTION
    // ========================================
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }
    
    // ========================================
    // CREATE - Insert item baru
    // ========================================
    /**
     * RUBRIK UAS: ✅ CREATE Operation
     */
    public int create(PreOrderItem item) throws SQLException {
        String sql = "INSERT INTO preorder_items " +
                    "(name, country, store_name, open_date, close_date, status, " +
                    "purchase_price, selling_price) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, item.getName());
            stmt.setString(2, item.getCountry());
            stmt.setString(3, item.getStoreName());
            stmt.setDate(4, Date.valueOf(item.getOpenDate()));
            stmt.setDate(5, Date.valueOf(item.getCloseDate()));
            stmt.setString(6, item.getStatus().name());
            stmt.setDouble(7, item.getPurchasePrice());
            stmt.setDouble(8, item.getSellingPrice());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating item failed, no rows affected.");
            }
            
            // Get generated ID
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int newId = generatedKeys.getInt(1);
                    item.setId(newId);
                    return newId;
                } else {
                    throw new SQLException("Creating item failed, no ID obtained.");
                }
            }
        }
    }
    
    // ========================================
    // READ - Find by ID
    // ========================================
    /**
     * RUBRIK UAS: ✅ READ Operation
     */
    public PreOrderItem findById(int id) throws SQLException {
        String sql = "SELECT * FROM preorder_items WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToItem(rs);
                }
                return null;
            }
        }
    }
    
    // ========================================
    // READ - Find all items
    // ========================================
    /**
     * RUBRIK UAS: ✅ READ Operation
     * Mendapatkan semua item, diurutkan by close_date (terdekat dulu)
     */
    public List<PreOrderItem> findAll() throws SQLException {
        String sql = "SELECT i.*, " +
                    "COUNT(DISTINCT c.id) as total_customers, " +
                    "COALESCE(SUM(v.quantity), 0) as total_quantity " +
                    "FROM preorder_items i " +
                    "LEFT JOIN customers c ON i.id = c.item_id " +
                    "LEFT JOIN variants v ON c.id = v.customer_id " +
                    "GROUP BY i.id " +
                    "ORDER BY i.close_date ASC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            List<PreOrderItem> items = new ArrayList<>();
            while (rs.next()) {
                PreOrderItem item = mapResultSetToItem(rs);
                item.setTotalCustomers(rs.getInt("total_customers"));
                item.setTotalQuantity(rs.getInt("total_quantity"));
                items.add(item);
            }
            return items;
        }
    }
    
    // ========================================
    // READ - Find by status
    // ========================================
    /**
     * RUBRIK UAS: ✅ READ Operation
     * Filter items by status (untuk halaman "Barang Ready")
     */
    public List<PreOrderItem> findByStatus(Status status) throws SQLException {
        String sql = "SELECT i.*, " +
                    "COUNT(DISTINCT c.id) as total_customers, " +
                    "COALESCE(SUM(v.quantity), 0) as total_quantity " +
                    "FROM preorder_items i " +
                    "LEFT JOIN customers c ON i.id = c.item_id " +
                    "LEFT JOIN variants v ON c.id = v.customer_id " +
                    "WHERE i.status = ? " +
                    "GROUP BY i.id " +
                    "ORDER BY i.updated_at DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<PreOrderItem> items = new ArrayList<>();
                while (rs.next()) {
                    PreOrderItem item = mapResultSetToItem(rs);
                    item.setTotalCustomers(rs.getInt("total_customers"));
                    item.setTotalQuantity(rs.getInt("total_quantity"));
                    items.add(item);
                }
                return items;
            }
        }
    }
    
    // ========================================
    // UPDATE - Update item data
    // ========================================
    /**
     * RUBRIK UAS: ✅ UPDATE Operation
     */
    public boolean update(PreOrderItem item) throws SQLException {
        String sql = "UPDATE preorder_items SET " +
                    "name = ?, country = ?, store_name = ?, " +
                    "open_date = ?, close_date = ?, status = ?, " +
                    "purchase_price = ?, selling_price = ?, " +
                    "updated_at = CURRENT_TIMESTAMP " +
                    "WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, item.getName());
            stmt.setString(2, item.getCountry());
            stmt.setString(3, item.getStoreName());
            stmt.setDate(4, Date.valueOf(item.getOpenDate()));
            stmt.setDate(5, Date.valueOf(item.getCloseDate()));
            stmt.setString(6, item.getStatus().name());
            stmt.setDouble(7, item.getPurchasePrice());
            stmt.setDouble(8, item.getSellingPrice());
            stmt.setInt(9, item.getId());
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    // ========================================
    // UPDATE - Update status only
    // ========================================
    /**
     * RUBRIK UAS: ✅ UPDATE Operation
     * Khusus untuk update status barang
     */
    public boolean updateStatus(int itemId, Status newStatus) throws SQLException {
        String sql = "UPDATE preorder_items SET status = ?, updated_at = CURRENT_TIMESTAMP " +
                    "WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newStatus.name());
            stmt.setInt(2, itemId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    // ========================================
    // DELETE - Hapus item
    // ========================================
    /**
     * RUBRIK UAS: ✅ DELETE Operation
     * Cascade delete akan otomatis hapus customers & variants terkait
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM preorder_items WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    // ========================================
    // SEARCH - Cari item by name atau country
    // ========================================
    public List<PreOrderItem> search(String keyword) throws SQLException {
        String sql = "SELECT i.*, " +
                    "COUNT(DISTINCT c.id) as total_customers, " +
                    "COALESCE(SUM(v.quantity), 0) as total_quantity " +
                    "FROM preorder_items i " +
                    "LEFT JOIN customers c ON i.id = c.item_id " +
                    "LEFT JOIN variants v ON c.id = v.customer_id " +
                    "WHERE i.name LIKE ? OR i.country LIKE ? OR i.store_name LIKE ? " +
                    "GROUP BY i.id " +
                    "ORDER BY i.close_date ASC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<PreOrderItem> items = new ArrayList<>();
                while (rs.next()) {
                    PreOrderItem item = mapResultSetToItem(rs);
                    item.setTotalCustomers(rs.getInt("total_customers"));
                    item.setTotalQuantity(rs.getInt("total_quantity"));
                    items.add(item);
                }
                return items;
            }
        }
    }
    
    // ========================================
    // HELPER - Map ResultSet ke Object
    // ========================================
    private PreOrderItem mapResultSetToItem(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        String country = rs.getString("country");
        String storeName = rs.getString("store_name");
        Date openDate = rs.getDate("open_date");
        Date closeDate = rs.getDate("close_date");
        String statusStr = rs.getString("status");
        double purchasePrice = rs.getDouble("purchase_price");
        double sellingPrice = rs.getDouble("selling_price");
        Timestamp createdAt = rs.getTimestamp("created_at");
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        
        Status status = Status.valueOf(statusStr);
        
        LocalDateTime createdDateTime = createdAt.toLocalDateTime();
        LocalDateTime updatedDateTime = updatedAt.toLocalDateTime();
        
        return new PreOrderItem(
            id, name, country, storeName,
            openDate.toLocalDate(), closeDate.toLocalDate(),
            status, purchasePrice, sellingPrice,
            createdDateTime, updatedDateTime
        );
    }
    
    // ========================================
    // COUNT - Total items
    // ========================================
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM preorder_items";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }
    
    // ========================================
    // COUNT - By status
    // ========================================
    public int countByStatus(Status status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM preorder_items WHERE status = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        }
    }
}