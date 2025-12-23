package util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.sql.Date;
import java.sql.Timestamp;

/**
 * Utility class untuk operasi tanggal
 * Helper untuk konversi dan formatting tanggal di seluruh aplikasi
 */
public class DateUtil {
    
    // ========================================
    // DATE FORMATTERS
    // ========================================
    
    /** Format: 01 Jan 2025 */
    public static final DateTimeFormatter DISPLAY_FORMAT = 
        DateTimeFormatter.ofPattern("dd MMM yyyy");
    
    /** Format: 01/01/2025 */
    public static final DateTimeFormatter SHORT_FORMAT = 
        DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    /** Format: 2025-01-01 (SQL format) */
    public static final DateTimeFormatter SQL_FORMAT = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    /** Format: 01 Jan 2025, 14:30 */
    public static final DateTimeFormatter DATETIME_FORMAT = 
        DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
    
    /** Format: 2025-01-01 14:30:00 (SQL datetime) */
    public static final DateTimeFormatter SQL_DATETIME_FORMAT = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    // ========================================
    // FORMATTING METHODS
    // ========================================
    
    /**
     * Format LocalDate ke display format (01 Jan 2025)
     */
    public static String formatDisplay(LocalDate date) {
        if (date == null) return "-";
        return date.format(DISPLAY_FORMAT);
    }
    
    /**
     * Format LocalDate ke short format (01/01/2025)
     */
    public static String formatShort(LocalDate date) {
        if (date == null) return "-";
        return date.format(SHORT_FORMAT);
    }
    
    /**
     * Format LocalDateTime ke display format
     */
    public static String formatDisplay(LocalDateTime dateTime) {
        if (dateTime == null) return "-";
        return dateTime.format(DATETIME_FORMAT);
    }
    
    /**
     * Format LocalDate ke SQL format (untuk query)
     */
    public static String formatSql(LocalDate date) {
        if (date == null) return null;
        return date.format(SQL_FORMAT);
    }
    
    /**
     * Format LocalDateTime ke SQL format
     */
    public static String formatSql(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return dateTime.format(SQL_DATETIME_FORMAT);
    }
    
    // ========================================
    // PARSING METHODS
    // ========================================
    
    /**
     * Parse string ke LocalDate (format: dd/MM/yyyy)
     */
    public static LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr, SHORT_FORMAT);
        } catch (Exception e) {
            System.err.println("Error parsing date: " + dateStr);
            return null;
        }
    }
    
    /**
     * Parse string ke LocalDate dengan custom format
     */
    public static LocalDate parseDate(String dateStr, DateTimeFormatter formatter) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr, formatter);
        } catch (Exception e) {
            System.err.println("Error parsing date with custom format: " + dateStr);
            return null;
        }
    }
    
    // ========================================
    // CONVERSION METHODS (Java ↔ SQL)
    // ========================================
    
    /**
     * Convert LocalDate to SQL Date
     */
    public static Date toSqlDate(LocalDate localDate) {
        if (localDate == null) return null;
        return Date.valueOf(localDate);
    }
    
    /**
     * Convert SQL Date to LocalDate
     */
    public static LocalDate toLocalDate(Date sqlDate) {
        if (sqlDate == null) return null;
        return sqlDate.toLocalDate();
    }
    
    /**
     * Convert LocalDateTime to SQL Timestamp
     */
    public static Timestamp toSqlTimestamp(LocalDateTime localDateTime) {
        if (localDateTime == null) return null;
        return Timestamp.valueOf(localDateTime);
    }
    
    /**
     * Convert SQL Timestamp to LocalDateTime
     */
    public static LocalDateTime toLocalDateTime(Timestamp timestamp) {
        if (timestamp == null) return null;
        return timestamp.toLocalDateTime();
    }
    
    // ========================================
    // DATE CALCULATION METHODS
    // ========================================
    
    /**
     * Hitung selisih hari antara dua tanggal
     */
    public static long daysBetween(LocalDate start, LocalDate end) {
        if (start == null || end == null) return 0;
        return ChronoUnit.DAYS.between(start, end);
    }
    
    /**
     * Hitung berapa hari dari sekarang ke tanggal target
     */
    public static long daysUntil(LocalDate targetDate) {
        if (targetDate == null) return 0;
        return ChronoUnit.DAYS.between(LocalDate.now(), targetDate);
    }
    
    /**
     * Hitung berapa hari dari tanggal tertentu sampai sekarang
     */
    public static long daysSince(LocalDate pastDate) {
        if (pastDate == null) return 0;
        return ChronoUnit.DAYS.between(pastDate, LocalDate.now());
    }
    
    /**
     * Tambah hari ke tanggal
     */
    public static LocalDate addDays(LocalDate date, int days) {
        if (date == null) return null;
        return date.plusDays(days);
    }
    
    /**
     * Kurangi hari dari tanggal
     */
    public static LocalDate subtractDays(LocalDate date, int days) {
        if (date == null) return null;
        return date.minusDays(days);
    }
    
    /**
     * Tambah bulan ke tanggal
     */
    public static LocalDate addMonths(LocalDate date, int months) {
        if (date == null) return null;
        return date.plusMonths(months);
    }
    
    // ========================================
    // VALIDATION METHODS
    // ========================================
    
    /**
     * Check apakah tanggal adalah hari ini
     */
    public static boolean isToday(LocalDate date) {
        if (date == null) return false;
        return date.equals(LocalDate.now());
    }
    
    /**
     * Check apakah tanggal sudah lewat
     */
    public static boolean isPast(LocalDate date) {
        if (date == null) return false;
        return date.isBefore(LocalDate.now());
    }
    
    /**
     * Check apakah tanggal di masa depan
     */
    public static boolean isFuture(LocalDate date) {
        if (date == null) return false;
        return date.isAfter(LocalDate.now());
    }
    
    /**
     * Check apakah tanggal dalam range tertentu
     */
    public static boolean isBetween(LocalDate date, LocalDate start, LocalDate end) {
        if (date == null || start == null || end == null) return false;
        return !date.isBefore(start) && !date.isAfter(end);
    }
    
    /**
     * Check apakah date2 setelah date1
     */
    public static boolean isAfter(LocalDate date1, LocalDate date2) {
        if (date1 == null || date2 == null) return false;
        return date1.isAfter(date2);
    }
    
    /**
     * Check apakah date2 sebelum date1
     */
    public static boolean isBefore(LocalDate date1, LocalDate date2) {
        if (date1 == null || date2 == null) return false;
        return date1.isBefore(date2);
    }
    
    // ========================================
    // DISPLAY HELPER METHODS
    // ========================================
    
    /**
     * Get nama hari dalam Bahasa Indonesia
     */
    public static String getDayNameIndonesian(LocalDate date) {
        if (date == null) return "-";
        
        String[] days = {"Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"};
        return days[date.getDayOfWeek().getValue() % 7];
    }
    
    /**
     * Get nama bulan dalam Bahasa Indonesia
     */
    public static String getMonthNameIndonesian(LocalDate date) {
        if (date == null) return "-";
        
        String[] months = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        };
        return months[date.getMonthValue() - 1];
    }
    
    /**
     * Format tanggal lengkap dalam Bahasa Indonesia
     * Contoh: "Senin, 01 Januari 2025"
     */
    public static String formatIndonesian(LocalDate date) {
        if (date == null) return "-";
        
        return String.format("%s, %02d %s %d",
            getDayNameIndonesian(date),
            date.getDayOfMonth(),
            getMonthNameIndonesian(date),
            date.getYear()
        );
    }
    
    /**
     * Get relative time description (hari ini, kemarin, besok, dll)
     */
    public static String getRelativeDescription(LocalDate date) {
        if (date == null) return "-";
        
        long days = daysUntil(date);
        
        if (days == 0) return "Hari ini";
        if (days == 1) return "Besok";
        if (days == -1) return "Kemarin";
        if (days > 1 && days <= 7) return days + " hari lagi";
        if (days < -1 && days >= -7) return Math.abs(days) + " hari yang lalu";
        if (days > 7) return formatDisplay(date);
        if (days < -7) return formatDisplay(date) + " (sudah lewat)";
        
        return formatDisplay(date);
    }
    
    /**
     * Get countdown description untuk deadline
     * Contoh: "10 hari lagi", "BESOK!", "SUDAH LEWAT"
     */
    public static String getCountdownDescription(LocalDate deadline) {
        if (deadline == null) return "-";
        
        long days = daysUntil(deadline);
        
        if (days < 0) return "SUDAH LEWAT";
        if (days == 0) return "HARI INI!";
        if (days == 1) return "BESOK!";
        if (days <= 7) return days + " HARI LAGI";
        if (days <= 30) return days + " hari lagi";
        
        return formatDisplay(deadline);
    }
    
    // ========================================
    // UTILITY METHODS
    // ========================================
    
    /**
     * Get current date
     */
    public static LocalDate now() {
        return LocalDate.now();
    }
    
    /**
     * Get current datetime
     */
    public static LocalDateTime nowDateTime() {
        return LocalDateTime.now();
    }
    
    /**
     * Get tanggal awal bulan ini
     */
    public static LocalDate getStartOfMonth() {
        return LocalDate.now().withDayOfMonth(1);
    }
    
    /**
     * Get tanggal akhir bulan ini
     */
    public static LocalDate getEndOfMonth() {
        LocalDate now = LocalDate.now();
        return now.withDayOfMonth(now.lengthOfMonth());
    }
    
    /**
     * Check apakah tahun kabisat
     */
    public static boolean isLeapYear(int year) {
        return LocalDate.of(year, 1, 1).isLeapYear();
    }
    
    /**
     * Get umur dalam tahun dari tanggal lahir
     */
    public static int getAge(LocalDate birthDate) {
        if (birthDate == null) return 0;
        return (int) ChronoUnit.YEARS.between(birthDate, LocalDate.now());
    }
}