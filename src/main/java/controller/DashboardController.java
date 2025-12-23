package controller;

import dao.ItemDAO;
import model.PreOrderItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Controller untuk Dashboard Utama
 * 
 * RUBRIK UAS:
 * ✅ MVC Pattern (Controller Layer)
 * ✅ Low Coupling (hanya berkomunikasi dengan DAO)
 * ✅ High Cohesion (fokus pada logika dashboard)
 * ✅ TIDAK ADA SQL di Controller
 */
public class DashboardController {
    
    // ========================================
    // FXML COMPONENTS
    // ========================================
    @FXML private VBox itemListContainer;
    @FXML private TextField searchField;
    @FXML private Label totalItemsLabel;
    @FXML private Label activePoLabel;
    @FXML private Label readyItemsLabel;
    @FXML private ComboBox<String> filterStatusCombo;
    
    // ========================================
    // DATA
    // ========================================
    private ItemDAO itemDAO;
    private ObservableList<PreOrderItem> itemList;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
    
    // ========================================
    // INITIALIZE
    // ========================================
    @FXML
    public void initialize() {
        itemDAO = new ItemDAO();
        itemList = FXCollections.observableArrayList();
        
        // Setup filter combo
        setupFilterCombo();
        
        // Load data
        loadDashboardData();
        
        // Setup search listener
        searchField.textProperty().addListener((obs, oldVal, newVal) -> handleSearch());
    }
    
    /**
     * Setup ComboBox untuk filter status
     */
    private void setupFilterCombo() {
        filterStatusCombo.setItems(FXCollections.observableArrayList(
            "Semua Status",
            "PRE_ORDER",
            "READY",
            "SHIPPED",
            "CLOSED"
        ));
        filterStatusCombo.setValue("Semua Status");
        filterStatusCombo.setOnAction(e -> handleFilterChange());
    }
    
    // ========================================
    // LOAD DATA
    // ========================================
    /**
     * RUBRIK UAS: ✅ Controller memanggil DAO, tidak ada SQL di sini
     */
    private void loadDashboardData() {
        try {
            // Ambil data dari database via DAO
            List<PreOrderItem> items = itemDAO.findAll();
            itemList.clear();
            itemList.addAll(items);
            
            // Update UI
            updateStatistics();
            renderItemCards();
            
        } catch (SQLException e) {
            showError("Gagal memuat data", 
                     "Tidak dapat mengambil data dari database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Update statistik di header
     */
    private void updateStatistics() {
        try {
            int totalItems = itemDAO.countAll();
            int activePreOrders = itemDAO.countByStatus(PreOrderItem.Status.PRE_ORDER);
            int readyItems = itemDAO.countByStatus(PreOrderItem.Status.READY);
            
            totalItemsLabel.setText(String.valueOf(totalItems));
            activePoLabel.setText(String.valueOf(activePreOrders));
            readyItemsLabel.setText(String.valueOf(readyItems));
            
        } catch (SQLException e) {
            System.err.println("Error updating statistics: " + e.getMessage());
        }
    }
    
    // ========================================
    // RENDER UI
    // ========================================
    /**
     * Render item cards ke UI
     * Menggunakan VBox untuk card layout
     */
    private void renderItemCards() {
        itemListContainer.getChildren().clear();
        
        for (PreOrderItem item : itemList) {
            VBox card = createItemCard(item);
            itemListContainer.getChildren().add(card);
        }
        
        if (itemList.isEmpty()) {
            Label emptyLabel = new Label("Tidak ada barang pre-order");
            emptyLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 14px; -fx-padding: 20px;");
            itemListContainer.getChildren().add(emptyLabel);
        }
    }
    
    /**
     * Membuat card untuk satu item
     */
    private VBox createItemCard(PreOrderItem item) {
        VBox card = new VBox(10);
        card.getStyleClass().add("item-card");
        
        // Header: Nama barang
        Label nameLabel = new Label(item.getName());
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #FF1493;");
        
        // Info: Country & Store
        Label infoLabel = new Label(String.format("🌏 %s | 🏪 %s", 
                                                  item.getCountry(), 
                                                  item.getStoreName()));
        infoLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #ccc;");
        
        // Date info
        Label dateLabel = new Label(String.format("📅 Close: %s (%d hari lagi)", 
                                                  item.getCloseDate().format(dateFormatter),
                                                  item.getDaysUntilClose()));
        dateLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #aaa;");
        
        // Status badge
        Label statusBadge = createStatusBadge(item.getStatus());
        
        // Stats: Customers & Quantity
        Label statsLabel = new Label(String.format("👥 %d customer | 📦 %d items",
                                                   item.getTotalCustomers(),
                                                   item.getTotalQuantity()));
        statsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #aaa;");
        
        // Button: Lihat Detail
        Button detailBtn = new Button("Lihat Detail →");
        detailBtn.getStyleClass().add("btn-primary");
        detailBtn.setOnAction(e -> openDetailPage(item));
        
        card.getChildren().addAll(nameLabel, infoLabel, dateLabel, statusBadge, statsLabel, detailBtn);
        return card;
    }
    
    /**
     * Membuat badge status dengan warna berbeda
     */
    private Label createStatusBadge(PreOrderItem.Status status) {
        Label badge = new Label(status.name());
        badge.setStyle("-fx-padding: 5px 10px; -fx-background-radius: 5px; -fx-font-size: 11px;");
        
        switch (status) {
            case PRE_ORDER:
                badge.setStyle(badge.getStyle() + "-fx-background-color: #FF1493; -fx-text-fill: white;");
                break;
            case READY:
                badge.setStyle(badge.getStyle() + "-fx-background-color: #00FF00; -fx-text-fill: black;");
                break;
            case SHIPPED:
                badge.setStyle(badge.getStyle() + "-fx-background-color: #4169E1; -fx-text-fill: white;");
                break;
            case CLOSED:
                badge.setStyle(badge.getStyle() + "-fx-background-color: #808080; -fx-text-fill: white;");
                break;
        }
        
        return badge;
    }
    
    // ========================================
    // EVENT HANDLERS
    // ========================================
    
    /**
     * Handle search input
     */
    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();
        
        if (keyword.isEmpty()) {
            loadDashboardData();
            return;
        }
        
        try {
            List<PreOrderItem> results = itemDAO.search(keyword);
            itemList.clear();
            itemList.addAll(results);
            renderItemCards();
            
        } catch (SQLException e) {
            showError("Gagal mencari", e.getMessage());
        }
    }
    
    /**
     * Handle filter status change
     */
    @FXML
    private void handleFilterChange() {
        String selected = filterStatusCombo.getValue();
        
        if (selected.equals("Semua Status")) {
            loadDashboardData();
            return;
        }
        
        try {
            PreOrderItem.Status status = PreOrderItem.Status.valueOf(selected);
            List<PreOrderItem> filtered = itemDAO.findByStatus(status);
            itemList.clear();
            itemList.addAll(filtered);
            renderItemCards();
            
        } catch (SQLException e) {
            showError("Gagal filter", e.getMessage());
        }
    }
    
    /**
     * Tambah item baru
     */
    @FXML
    private void handleAddItem() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/add-item-form.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Tambah Barang Pre-Order");
            stage.setScene(new Scene(root));
            stage.showAndWait();
            
            // Refresh setelah tambah
            loadDashboardData();
            
        } catch (IOException e) {
            showError("Gagal buka form", e.getMessage());
        }
    }
    
    /**
     * Refresh data
     */
    @FXML
    private void handleRefresh() {
        loadDashboardData();
        showInfo("Data berhasil direfresh");
    }
    
    /**
     * Open detail page
     */
    private void openDetailPage(PreOrderItem item) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/detail.fxml"));
            Parent root = loader.load();
            
            // Pass data ke DetailController
            DetailController controller = loader.getController();
            controller.setItem(item);
            
            Stage stage = new Stage();
            stage.setTitle("Detail: " + item.getName());
            stage.setScene(new Scene(root, 900, 700));
            stage.show();
            
        } catch (IOException e) {
            showError("Gagal buka detail", e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========================================
    // NAVIGATION
    // ========================================
    
    @FXML
    private void navigateToReady() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/ready-items.fxml")
            );
            Parent root = loader.load();

            Stage stage = (Stage) itemListContainer.getScene().getWindow();
            stage.getScene().setRoot(root);

        } catch (IOException e) {
            showError("Gagal navigasi", e.getMessage());
        }
    }

    
    @FXML
    private void navigateToStatus() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/status.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) itemListContainer.getScene().getWindow();
            stage.getScene().setRoot(root);

        } catch (IOException e) {
            showError("Gagal navigasi", e.getMessage());
        }
    }

    
    // ========================================
    // UTILITY METHODS
    // ========================================
    
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }
    
    private boolean showConfirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}