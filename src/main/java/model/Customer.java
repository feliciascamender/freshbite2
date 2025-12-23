package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import interfaces.StatusHandler;

public class Customer extends BaseEntity implements interfaces.StatusHandler {
    
    // Enum untuk payment status
    public enum PaymentStatus {
        DP, LUNAS
    }
    
    // Enum untuk shipping status
    public enum ShippingStatus {
        NOT_SHIPPED, READY_TO_SHIP, SHIPPED
    }
    
    // ========================================
    // PRIVATE ATTRIBUTES
    // ========================================
    private int itemId;
    private String name;
    private String address;
    private String phone;
    private PaymentStatus paymentStatus;
    private double paymentAmount;
    private ShippingStatus shippingStatus;
    private LocalDate shippedDate;
    private LocalDateTime orderDate;
    
    // ========================================
    // CONSTRUCTORS (Overloading)
    // ========================================
    
    public Customer() {
        super();
        this.paymentStatus = PaymentStatus.DP;
        this.shippingStatus = ShippingStatus.NOT_SHIPPED;
        this.orderDate = LocalDateTime.now();
    }
    
    public Customer(int itemId, String name, String address, String phone) {
        this();
        this.itemId = itemId;
        this.name = name;
        this.address = address;
        this.phone = phone;
    }
    
    public Customer(int itemId, String name, String address, String phone,
                    PaymentStatus paymentStatus, double paymentAmount) {
        this(itemId, name, address, phone);
        this.paymentStatus = paymentStatus;
        this.paymentAmount = paymentAmount;
    }
    
    public Customer(int id, int itemId, String name, String address, String phone,
                    PaymentStatus paymentStatus, double paymentAmount,
                    ShippingStatus shippingStatus, LocalDate shippedDate,
                    LocalDateTime orderDate, LocalDateTime createdAt, LocalDateTime updatedAt) {
        super(id, createdAt, updatedAt);
        this.itemId = itemId;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.paymentStatus = paymentStatus;
        this.paymentAmount = paymentAmount;
        this.shippingStatus = shippingStatus;
        this.shippedDate = shippedDate;
        this.orderDate = orderDate;
    }
    
    // ========================================
    // OVERRIDE ABSTRACT METHODS
    // ========================================
    
    @Override
    public boolean validate() {
        if (name == null || name.trim().isEmpty()) return false;
        if (address == null || address.trim().isEmpty()) return false;
        if (itemId <= 0) return false;
        if (paymentAmount < 0) return false;
        return true;
    }
    
    @Override
    public String getDescription() {
        return String.format("%s - %s (Rp %.0f)", name, paymentStatus, paymentAmount);
    }
    
    // ========================================
    // IMPLEMENTS StatusHandler
    // ========================================
    
    @Override
    public boolean updateStatus(String newStatus) {
        try {
            this.shippingStatus = ShippingStatus.valueOf(newStatus.toUpperCase());
            
            if (this.shippingStatus == ShippingStatus.SHIPPED && this.shippedDate == null) {
                this.shippedDate = LocalDate.now();
            }
            
            touch();
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    @Override
    public boolean isReady() {
        return shippingStatus == ShippingStatus.READY_TO_SHIP || 
               shippingStatus == ShippingStatus.SHIPPED;
    }
    
    @Override
    public String getCurrentStatus() {
        return shippingStatus.name();
    }
    
    @Override
    public String[] getAvailableStatuses() {
        return new String[]{"NOT_SHIPPED", "READY_TO_SHIP", "SHIPPED"};
    }
    
    // ========================================
    // BUSINESS METHODS
    // ========================================
    
    public boolean isFullyPaid() {
        return paymentStatus == PaymentStatus.LUNAS;
    }
    
    public boolean canShip() {
        return isFullyPaid() && (shippingStatus == ShippingStatus.READY_TO_SHIP);
    }
    
    public void markAsShipped() {
        this.shippingStatus = ShippingStatus.SHIPPED;
        this.shippedDate = LocalDate.now();
        touch();
    }
    
    // ========================================
    // GETTERS & SETTERS
    // ========================================
    
    public int getItemId() {
        return itemId;
    }
    
    public void setItemId(int itemId) {
        this.itemId = itemId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
        touch();
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
        touch();
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
        touch();
    }
    
    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }
    
    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
        touch();
    }
    
    public double getPaymentAmount() {
        return paymentAmount;
    }
    
    public void setPaymentAmount(double paymentAmount) {
        this.paymentAmount = paymentAmount;
        touch();
    }
    
    public ShippingStatus getShippingStatus() {
        return shippingStatus;
    }
    
    public void setShippingStatus(ShippingStatus shippingStatus) {
        this.shippingStatus = shippingStatus;
        touch();
    }
    
    public LocalDate getShippedDate() {
        return shippedDate;
    }
    
    public void setShippedDate(LocalDate shippedDate) {
        this.shippedDate = shippedDate;
        touch();
    }
    
    public LocalDateTime getOrderDate() {
        return orderDate;
    }
    
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }
    
    @Override
    public String toString() {
        return String.format("Customer[id=%d, name='%s', payment=%s, shipping=%s]",
                           getId(), name, paymentStatus, shippingStatus);
    }
}