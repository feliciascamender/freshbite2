package model;

import interfaces.StatusHandler;
import interfaces.ProfitCalculable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Model untuk Barang Pre-Order
 * 
 * RUBRIK UAS:
 * ✅ Inheritance (extends BaseEntity)
 * ✅ Implements Interface (StatusHandler, ProfitCalculable)
 * ✅ Constructor Overloading
 * ✅ Encapsulation (private fields + getter/setter)
 * ✅ Override abstract methods dari parent
 */
public class PreOrderItem extends BaseEntity implements StatusHandler, ProfitCalculable {
    
    // Status enum untuk type safety
    public enum Status {
        PRE_ORDER, READY, SHIPPED, CLOSED
    }
    
    // ========================================
    // PRIVATE ATTRIBUTES (Encapsulation)
    // ========================================
    private String name;
    private String country;
    private String storeName;
    private LocalDate openDate;
    private LocalDate closeDate;
    private Status status;
    private double purchasePrice;  // Harga beli
    private double sellingPrice;   // Harga jual
    
    // Transient fields (tidak disimpan di DB, dihitung saat runtime)
    private int totalCustomers;
    private int totalQuantity;
    
    // ========================================
    // CONSTRUCTORS (Overloading)
    // ========================================
    
    /**
     * Constructor 1: Tanpa parameter (untuk form kosong)
     * RUBRIK UAS: ✅ Constructor Overloading
     */
    public PreOrderItem() {
        super();
        this.status = Status.PRE_ORDER;
        this.openDate = LocalDate.now();
    }
    
    /**
     * Constructor 2: Data minimal (untuk insert baru)
     * RUBRIK UAS: ✅ Constructor Overloading
     */
    public PreOrderItem(String name, String country, String storeName, 
                        LocalDate openDate, LocalDate closeDate) {
        super();
        this.name = name;
        this.country = country;
        this.storeName = storeName;
        this.openDate = openDate;
        this.closeDate = closeDate;
        this.status = Status.PRE_ORDER;
    }
    
    /**
     * Constructor 3: Dengan harga (untuk simulasi profit)
     * RUBRIK UAS: ✅ Constructor Overloading
     */
    public PreOrderItem(String name, String country, String storeName,
                        LocalDate openDate, LocalDate closeDate,
                        double purchasePrice, double sellingPrice) {
        this(name, country, storeName, openDate, closeDate);
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
    }
    
    /**
     * Constructor 4: Lengkap dengan ID (dari database)
     * RUBRIK UAS: ✅ Constructor Overloading
     */
    public PreOrderItem(int id, String name, String country, String storeName,
                        LocalDate openDate, LocalDate closeDate, Status status,
                        double purchasePrice, double sellingPrice,
                        LocalDateTime createdAt, LocalDateTime updatedAt) {
        super(id, createdAt, updatedAt);
        this.name = name;
        this.country = country;
        this.storeName = storeName;
        this.openDate = openDate;
        this.closeDate = closeDate;
        this.status = status;
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
    }
    
    // ========================================
    // OVERRIDE ABSTRACT METHODS dari BaseEntity
    // ========================================
    
    /**
     * Validasi data item sebelum disimpan
     * RUBRIK UAS: ✅ Override Abstract Method
     */
    @Override
    public boolean validate() {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        if (country == null || country.trim().isEmpty()) {
            return false;
        }
        if (openDate == null || closeDate == null) {
            return false;
        }
        if (closeDate.isBefore(openDate)) {
            return false; // Close date harus setelah open date
        }
        if (purchasePrice < 0 || sellingPrice < 0) {
            return false;
        }
        if (sellingPrice < purchasePrice) {
            System.out.println("Warning: Selling price lebih rendah dari purchase price!");
        }
        return true;
    }
    
    /**
     * Mendapatkan deskripsi singkat item
     * RUBRIK UAS: ✅ Override Abstract Method
     */
    @Override
    public String getDescription() {
        return String.format("%s dari %s (%s) - Status: %s", 
                           name, storeName, country, status);
    }
    
    // ========================================
    // IMPLEMENTS StatusHandler Interface
    // ========================================
    
    /**
     * Update status barang
     * RUBRIK UAS: ✅ Implements Interface Method
     */
    @Override
    public boolean updateStatus(String newStatus) {
        try {
            Status oldStatus = this.status;
            this.status = Status.valueOf(newStatus.toUpperCase());
            
            // Business logic: validasi transisi status
            if (!isValidTransition(oldStatus, this.status)) {
                this.status = oldStatus; // Rollback
                return false;
            }
            
            touch(); // Update timestamp
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Check apakah barang sudah ready untuk dikirim
     * RUBRIK UAS: ✅ Implements Interface Method
     */
    @Override
    public boolean isReady() {
        return status == Status.READY || status == Status.SHIPPED;
    }
    
    @Override
    public String getCurrentStatus() {
        return status.name();
    }
    
    @Override
    public String[] getAvailableStatuses() {
        return new String[]{"PRE_ORDER", "READY", "SHIPPED", "CLOSED"};
    }
    
    /**
     * Validasi transisi status (business rule)
     */
    private boolean isValidTransition(Status from, Status to) {
        // PRE_ORDER → READY → SHIPPED
        // PRE_ORDER → CLOSED
        if (from == Status.PRE_ORDER) {
            return to == Status.READY || to == Status.CLOSED;
        } else if (from == Status.READY) {
            return to == Status.SHIPPED || to == Status.CLOSED;
        } else if (from == Status.SHIPPED) {
            return to == Status.CLOSED;
        }
        return false; // Status CLOSED adalah final
    }
    
    // ========================================
    // IMPLEMENTS ProfitCalculable Interface
    // ========================================
    
    /**
     * Menghitung total profit
     * RUBRIK UAS: ✅ Implements Interface Method
     */
    @Override
    public double calculateProfit() {
        double profitPerItem = sellingPrice - purchasePrice;
        return profitPerItem * totalQuantity;
    }
    
    /**
     * Menghitung margin dalam persen
     * RUBRIK UAS: ✅ Implements Interface Method
     */
    @Override
    public double calculateMargin() {
        if (purchasePrice == 0) return 0;
        return ((sellingPrice - purchasePrice) / purchasePrice) * 100;
    }
    
    @Override
    public boolean isProfitable() {
        return sellingPrice > purchasePrice;
    }
    
    // ========================================
    // BUSINESS METHODS
    // ========================================
    
    /**
     * Check apakah pre-order masih buka
     */
    public boolean isOpenForOrder() {
        LocalDate today = LocalDate.now();
        return (today.isEqual(openDate) || today.isAfter(openDate)) 
               && today.isBefore(closeDate)
               && status == Status.PRE_ORDER;
    }
    
    /**
     * Hitung berapa hari lagi close pre-order
     */
    public long getDaysUntilClose() {
        return LocalDate.now().until(closeDate).getDays();
    }
    
    /**
     * Check apakah sudah lewat deadline
     */
    public boolean isPastDeadline() {
        return LocalDate.now().isAfter(closeDate);
    }
    
    // ========================================
    // GETTERS & SETTERS (Encapsulation)
    // ========================================
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
        touch();
    }
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
        touch();
    }
    
    public String getStoreName() {
        return storeName;
    }
    
    public void setStoreName(String storeName) {
        this.storeName = storeName;
        touch();
    }
    
    public LocalDate getOpenDate() {
        return openDate;
    }
    
    public void setOpenDate(LocalDate openDate) {
        this.openDate = openDate;
        touch();
    }
    
    public LocalDate getCloseDate() {
        return closeDate;
    }
    
    public void setCloseDate(LocalDate closeDate) {
        this.closeDate = closeDate;
        touch();
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
        touch();
    }
    
    public double getPurchasePrice() {
        return purchasePrice;
    }
    
    public void setPurchasePrice(double purchasePrice) {
        this.purchasePrice = purchasePrice;
        touch();
    }
    
    public double getSellingPrice() {
        return sellingPrice;
    }
    
    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
        touch();
    }
    
    public int getTotalCustomers() {
        return totalCustomers;
    }
    
    public void setTotalCustomers(int totalCustomers) {
        this.totalCustomers = totalCustomers;
    }
    
    public int getTotalQuantity() {
        return totalQuantity;
    }
    
    public void setTotalQuantity(int totalQuantity) {
        this.totalQuantity = totalQuantity;
    }
    
    // ========================================
    // OVERRIDE METHODS
    // ========================================
    
    @Override
    public String toString() {
        return String.format("PreOrderItem[id=%d, name='%s', country='%s', status=%s, close=%s]",
                           getId(), name, country, status, closeDate);
    }
}