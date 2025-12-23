package interfaces;

public interface StatusHandler {
    
    /**
     * Update status entity
     * @param newStatus status baru
     * @return true jika berhasil update
     */
    boolean updateStatus(String newStatus);
    
    /**
     * Check apakah entity sudah ready/selesai
     * @return true jika sudah ready
     */
    boolean isReady();
    
    /**
     * Mendapatkan status saat ini
     * @return nama status
     */
    String getCurrentStatus();
    
    /**
     * Mendapatkan semua kemungkinan status
     * @return array status yang valid
     */
    String[] getAvailableStatuses();
}
