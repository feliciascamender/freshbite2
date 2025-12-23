package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kelas untuk mengelola koneksi database MySQL
 * Menggunakan Singleton Pattern untuk efisiensi koneksi
 * 
 * RUBRIK UAS: ✅ JDBC Connection Handler
 */
public class DatabaseConnection {
    
    // ========================================
    // DATABASE CONFIGURATION
    // ========================================
    private static final String DB_URL = "jdbc:mysql://localhost:3306/resello_db";
    private static final String DB_USER = "root";  // Ganti sesuai setup MySQL
    private static final String DB_PASSWORD = "";  // Ganti sesuai password MySQL
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    
    // Singleton instance
    private static DatabaseConnection instance;
    private Connection connection;
    
    // ========================================
    // PRIVATE CONSTRUCTOR (Singleton Pattern)
    // ========================================
    private DatabaseConnection() {
        try {
            // Load MySQL JDBC Driver
            Class.forName(DB_DRIVER);
            System.out.println("✅ MySQL JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL JDBC Driver not found!");
            System.err.println("Pastikan mysql-connector-java ada di dependencies");
            e.printStackTrace();
        }
    }
    
    // ========================================
    // GET SINGLETON INSTANCE
    // ========================================
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }
    
    // ========================================
    // GET DATABASE CONNECTION
    // ========================================
    /**
     * Mendapatkan koneksi database aktif
     * Membuat koneksi baru jika belum ada atau sudah tertutup
     * 
     * @return Connection object
     * @throws SQLException jika koneksi gagal
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("✅ Database connected: " + DB_URL);
            } catch (SQLException e) {
                System.err.println("❌ Failed to connect to database!");
                System.err.println("URL: " + DB_URL);
                System.err.println("User: " + DB_USER);
                System.err.println("\nPastikan:");
                System.err.println("1. MySQL server sudah running");
                System.err.println("2. Database 'resello_db' sudah dibuat");
                System.err.println("3. Username dan password benar");
                System.err.println("4. Import file resello_db.sql");
                throw e;
            }
        }
        return connection;
    }
    
    // ========================================
    // TEST CONNECTION
    // ========================================
    /**
     * Test koneksi database
     * @return true jika koneksi berhasil
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Connection test failed: " + e.getMessage());
            return false;
        }
    }
    
    // ========================================
    // CLOSE CONNECTION
    // ========================================
    /**
     * Menutup koneksi database
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("✅ Database connection closed");
            } catch (SQLException e) {
                System.err.println("❌ Error closing connection: " + e.getMessage());
            }
        }
    }
    
    // ========================================
    // UTILITY METHODS
    // ========================================
    
    /**
     * Mendapatkan informasi database
     */
    public String getDatabaseInfo() {
        try (Connection conn = getConnection()) {
            return String.format("Database: %s | User: %s | AutoCommit: %s",
                               conn.getCatalog(),
                               conn.getMetaData().getUserName(),
                               conn.getAutoCommit());
        } catch (SQLException e) {
            return "Unable to get database info: " + e.getMessage();
        }
    }
    
    /**
     * Set auto-commit mode
     */
    public void setAutoCommit(boolean autoCommit) throws SQLException {
        Connection conn = getConnection();
        conn.setAutoCommit(autoCommit);
    }
    
    /**
     * Commit transaction
     */
    public void commit() throws SQLException {
        Connection conn = getConnection();
        if (!conn.getAutoCommit()) {
            conn.commit();
        }
    }
    
    /**
     * Rollback transaction
     */
    public void rollback() throws SQLException {
        Connection conn = getConnection();
        if (!conn.getAutoCommit()) {
            conn.rollback();
        }
    }
}


// ========================================
// CARA PENGGUNAAN DI DAO CLASS:
// ========================================
/*

// Contoh di ItemDAO.java:
public class ItemDAO {
    
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }
    
    public List<PreOrderItem> findAll() throws SQLException {
        String sql = "SELECT * FROM preorder_items";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            List<PreOrderItem> items = new ArrayList<>();
            while (rs.next()) {
                items.add(mapResultSetToItem(rs));
            }
            return items;
        }
    }
}

*/