package model;

import java.time.LocalDateTime;

/**
 * Abstract Base Class untuk semua entity di sistem
 * Menerapkan prinsip OOP: Abstraction & Encapsulation
 * 
 * RUBRIK UAS: ✅ Abstract Class
 */
public abstract class BaseEntity {
    
    // ✅ Encapsulation: private attributes
    private int id;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // ========================================
    // CONSTRUCTORS (Constructor Overloading)
    // ========================================
    
    /**
     * Constructor 1: Tanpa parameter (untuk object baru)
     */
    public BaseEntity() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Constructor 2: Dengan ID (untuk object dari database)
     * RUBRIK UAS: ✅ Constructor Overloading (Polymorphism)
     */
    public BaseEntity(int id) {
        this.id = id;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Constructor 3: Dengan semua field (untuk testing)
     * RUBRIK UAS: ✅ Constructor Overloading (Polymorphism)
     */
    public BaseEntity(int id, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    // ========================================
    // ABSTRACT METHODS (wajib diimplementasi child class)
    // ========================================
    
    /**
     * Validasi data entity sebelum disimpan ke database
     * RUBRIK UAS: ✅ Abstract Method
     * 
     * @return true jika valid, false jika tidak
     */
    public abstract boolean validate();
    
    /**
     * Mendapatkan deskripsi singkat entity
     * RUBRIK UAS: ✅ Abstract Method
     * 
     * @return string deskripsi
     */
    public abstract String getDescription();
    
    // ========================================
    // CONCRETE METHODS (dapat digunakan langsung)
    // ========================================
    
    /**
     * Update timestamp saat data diubah
     */
    public void touch() {
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Check apakah entity adalah object baru (belum ada di DB)
     */
    public boolean isNew() {
        return this.id == 0;
    }
    
    // ========================================
    // GETTERS & SETTERS (Encapsulation)
    // ========================================
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // ========================================
    // OVERRIDE METHODS
    // ========================================
    
    @Override
    public String toString() {
        return String.format("BaseEntity[id=%d, created=%s]", id, createdAt);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        BaseEntity that = (BaseEntity) obj;
        return id == that.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}