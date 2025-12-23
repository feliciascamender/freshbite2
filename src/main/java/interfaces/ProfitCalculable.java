package interfaces;

public interface ProfitCalculable {
    
    /**
     * Menghitung total profit dari penjualan
     * Profit = (Selling Price - Purchase Price) × Quantity Sold
     * 
     * @return total profit dalam Rupiah
     */
    double calculateProfit();
    
    /**
     * Menghitung margin profit dalam persen
     * Margin = ((Selling - Purchase) / Purchase) × 100%
     * 
     * @return persentase margin
     */
    double calculateMargin();
    
    /**
     * Check apakah penjualan menguntungkan
     * @return true jika profit > 0
     */
    boolean isProfitable();
}