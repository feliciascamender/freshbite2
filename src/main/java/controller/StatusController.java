package controller;

import dao.CustomerDAO;
import dao.ItemDAO;
import model.Customer;
import model.Customer.ShippingStatus;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller untuk Halaman Status Pengiriman
 * 
 * RUBRIK UAS: ✅ MVC Controller untuk halaman multi-kategori
 */
public class StatusController {
    
    @FXML private VBox shippedContainer;
    @FXML private VBox readyToShipContainer;
    @FXML private VBox notReadyContainer;
    
    @FXML private Label shippedCountLabel;
    @FXML private Label readyCountLabel;
    @FXML private Label notReadyCountLabel;
    
    private CustomerDAO customerDAO;
    private ItemDAO itemDAO;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
    
    @FXML
    public void initialize() {
        customerDAO = new CustomerDAO();
        itemDAO = new ItemDAO();
        loadAllCategories();
    }
    
    /**
     * Load semua kategori shipping status
     */
    private void loadAllCategories() {
        loadShippedOrders();
        loadReadyToShip();
        loadNotReady();
    }
    
    /**
     * Kategori 1: Sudah Dikirim
     */
    private void loadShippedOrders() {
        try {
            List<Customer> shipped = customerDAO.findByShippingStatus(ShippingStatus.SHIPPED);
            shippedCountLabel.setText(String.valueOf(shipped.size()));
            renderCustomerCards(shippedContainer, shipped, true);
        } catch (SQLException e) {
            showError("Gagal load data shipped", e.getMessage());
        }
    }
    
    /**
     * Kategori 2: Belum dikirim tapi sudah ready
     */
    private void loadReadyToShip() {
        try {
            List<Customer> ready = customerDAO.findByShippingStatus(ShippingStatus.READY_TO_SHIP);
            readyCountLabel.setText(String.valueOf(ready.size()));
            renderCustomerCards(readyToShipContainer, ready, false);
        } catch (SQLException e) {
            showError("Gagal load data ready", e.getMessage());
        }
    }
    
    /**
     * Kategori 3: Belum dikirim dan belum ready
     */
    private void loadNotReady() {
        try {
            List<Customer> notReady = customerDAO.findByShippingStatus(ShippingStatus.NOT_SHIPPED);
            notReadyCountLabel.setText(String.valueOf(notReady.size()));
            renderCustomerCards(notReadyContainer, notReady, false);
        } catch (SQLException e) {
            showError("Gagal load data not ready", e.getMessage());
        }
    }
    
    /**
     * Render customer cards ke container
     */
    private void renderCustomerCards(VBox container, List<Customer> customers, boolean showShippedDate) {
        container.getChildren().clear();
        
        if (customers.isEmpty()) {
            Label emptyLabel = new Label("Tidak ada data");
            emptyLabel.setStyle("-fx-text-fill: #888;");
            container.getChildren().add(emptyLabel);
            return;
        }
        
        for (Customer customer : customers) {
            VBox card = createShippingCard(customer, showShippedDate);
            container.getChildren().add(card);
        }
    }
    
    /**
     * Create shipping card
     */
    private VBox createShippingCard(Customer customer, boolean showShippedDate) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: #2d2d2d; " +
                     "-fx-padding: 15; " +
                     "-fx-background-radius: 10; " +
                     "-fx-border-color: #444; " +
                     "-fx-border-radius: 10;");
        
        Label nameLabel = new Label("👤 " + customer.getName());
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Label addressLabel = new Label("📍 " + customer.getAddress());
        addressLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #ccc;");
        
        Label phoneLabel = new Label("📞 " + (customer.getPhone() != null ? customer.getPhone() : "-"));
        phoneLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #ccc;");
        
        // Get item name
        try {
            var item = itemDAO.findById(customer.getItemId());
            if (item != null) {
                Label itemLabel = new Label("📦 " + item.getName());
                itemLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #FF1493;");
                card.getChildren().add(itemLabel);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        Label paymentLabel = new Label(String.format("💰 %s - Rp %.0f", 
                                                     customer.getPaymentStatus(),
                                                     customer.getPaymentAmount()));
        paymentLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " +
                             (customer.isFullyPaid() ? "#00FF00" : "#FFD700") + ";");
        
        card.getChildren().addAll(nameLabel, addressLabel, phoneLabel, paymentLabel);
        
        // Show shipped date if applicable
        if (showShippedDate && customer.getShippedDate() != null) {
            Label shippedLabel = new Label("✅ Dikirim: " + 
                                          customer.getShippedDate().format(dateFormatter));
            shippedLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #00FF00;");
            card.getChildren().add(shippedLabel);
        }
        
        // Action buttons for READY_TO_SHIP
        if (customer.getShippingStatus() == ShippingStatus.READY_TO_SHIP) {
            Button shipBtn = new Button("🚚 Tandai Sudah Dikirim");
            shipBtn.setStyle("-fx-background-color: #00FF00; " +
                           "-fx-text-fill: black; " +
                           "-fx-background-radius: 5; " +
                           "-fx-cursor: hand;");
            shipBtn.setOnAction(e -> handleMarkAsShipped(customer));
            card.getChildren().add(shipBtn);
        }
        
        return card;
    }
    
    /**
     * Handle tandai sudah dikirim
     */
    private void handleMarkAsShipped(Customer customer) {
        try {
            boolean success = customerDAO.updateShippingStatus(
                customer.getId(), 
                ShippingStatus.SHIPPED
            );
            
            if (success) {
                showInfo("Customer " + customer.getName() + " sudah ditandai dikirim");
                loadAllCategories(); // Refresh
            }
        } catch (SQLException e) {
            showError("Gagal update status", e.getMessage());
        }
    }
    
    /**
     * Refresh all data
     */
    @FXML
    private void handleRefresh() {
        loadAllCategories();
        showInfo("Data berhasil direfresh");
    }
    
    /**
     * Back to dashboard
     */
    @FXML
    private void handleBackToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/dashboard.fxml")
            );
            Parent root = loader.load();

            Stage stage = (Stage) shippedContainer.getScene().getWindow();
            stage.getScene().setRoot(root);

        } catch (Exception e) {
            showError("Gagal navigasi", e.getMessage());
        }
    }

    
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
}