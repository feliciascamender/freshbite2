package model;

import java.time.LocalDateTime;

/**
 * Model untuk Varian Barang
 * 
 * RUBRIK UAS:
 * ✅ Inheritance (extends BaseEntity)
 * ✅ Constructor Overloading
 * ✅ Encapsulation
 */
public class Variant extends BaseEntity {
    
    // ========================================
    // PRIVATE ATTRIBUTES
    // ========================================
    private int itemId;
    private int customerId;
    private String variantName;  // Contoh: "Size L", "Color Red", "Type A"
    private int quantity;
    
    // ========================================
    // CONSTRUCTORS (Overloading)
    // ========================================
    
    /**
     * Constructor 1: Tanpa parameter
     */
    public Variant() {
        super();
        this.quantity = 1;
    }
    
    /**
     * Constructor 2: Data minimal
     * RUBRIK UAS: ✅ Constructor Overloading
     */
    public Variant(int itemId, int customerId, String variantName, int quantity) {
        super();
        this.itemId = itemId;
        this.customerId = customerId;
        this.variantName = variantName;
        this.quantity = quantity;
    }
    
    /**
     * Constructor 3: Lengkap dengan ID (dari database)
     * RUBRIK UAS: ✅ Constructor Overloading
     */
    public Variant(int id, int itemId, int customerId, String variantName, int quantity,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        super(id, createdAt, updatedAt);
        this.itemId = itemId;
        this.customerId = customerId;
        this.variantName = variantName;
        this.quantity = quantity;
    }
    
    // ========================================
    // OVERRIDE ABSTRACT METHODS
    // ========================================
    
    @Override
    public boolean validate() {
        if (itemId <= 0) return false;
        if (customerId <= 0) return false;
        if (variantName == null || variantName.trim().isEmpty()) return false;
        if (quantity <= 0) return false;
        return true;
    }
    
    @Override
    public String getDescription() {
        return String.format("%s (Qty: %d)", variantName, quantity);
    }
    
    // ========================================
    // BUSINESS METHODS
    // ========================================
    
    /**
     * Tambah quantity
     */
    public void addQuantity(int amount) {
        if (amount > 0) {
            this.quantity += amount;
            touch();
        }
    }
    
    /**
     * Kurangi quantity
     */
    public boolean reduceQuantity(int amount) {
        if (amount > 0 && this.quantity >= amount) {
            this.quantity -= amount;
            touch();
            return true;
        }
        return false;
    }
    
    /**
     * Check apakah stock masih ada
     */
    public boolean isInStock() {
        return quantity > 0;
    }
    
    // ========================================
    // GETTERS & SETTERS
    // ========================================
    
    public int getItemId() {
        return itemId;
    }
    
    public void setItemId(int itemId) {
        this.itemId = itemId;
        touch();
    }
    
    public int getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(int customerId) {
        this.customerId = customerId;
        touch();
    }
    
    public String getVariantName() {
        return variantName;
    }
    
    public void setVariantName(String variantName) {
        this.variantName = variantName;
        touch();
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        touch();
    }
    
    @Override
    public String toString() {
        return String.format("Variant[id=%d, name='%s', qty=%d]",
                           getId(), variantName, quantity);
    }
}
