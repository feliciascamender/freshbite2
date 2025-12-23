package controller;

import dao.CustomerDAO;
import dao.ItemDAO;
import dao.VariantDAO;
import model.Customer;
import model.PreOrderItem;
import model.Variant;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Controller untuk Halaman Detail Barang Pre-Order (FIXED)
 * FIX: Pop-up centered on screen
 */
public class DetailController {
    
    @FXML private Label itemNameLabel;
    @FXML private Label countryLabel;
    @FXML private Label storeLabel;
    @FXML private Label openDateLabel;
    @FXML private Label closeDateLabel;
    @FXML private Label statusLabel;
    @FXML private Label daysLeftLabel;
    @FXML private Label totalCustomersLabel;
    @FXML private Label totalQuantityLabel;
    @FXML private Label totalRevenueLabel;
    @FXML private Label profitLabel;
    @FXML private Label marginLabel;
    
    @FXML private VBox customerListContainer;
    @FXML private VBox variantListContainer;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private Button updateStatusBtn;
    
    private PreOrderItem currentItem;
    private ItemDAO itemDAO;
    private CustomerDAO customerDAO;
    private VariantDAO variantDAO;
    private ObservableList<Customer> customers;
    private ObservableList<Variant> variants;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
    
    @FXML
    public void initialize() {
        itemDAO = new ItemDAO();
        customerDAO = new CustomerDAO();
        variantDAO = new VariantDAO();
        customers = FXCollections.observableArrayList();
        variants = FXCollections.observableArrayList();
        
        setupStatusComboBox();
    }
    
    public void setItem(PreOrderItem item) {
        this.currentItem = item;
        loadItemDetails();
        loadCustomers();
        loadVariants();
    }
    
    private void setupStatusComboBox() {
        statusComboBox.setItems(FXCollections.observableArrayList(
            "PRE_ORDER", "READY", "SHIPPED", "CLOSED"
        ));
    }
    
    private void loadItemDetails() {
        if (currentItem == null) return;
        
        itemNameLabel.setText(currentItem.getName());
        countryLabel.setText("🌏 " + currentItem.getCountry());
        storeLabel.setText("🏪 " + currentItem.getStoreName());
        openDateLabel.setText("Open: " + currentItem.getOpenDate().format(dateFormatter));
        closeDateLabel.setText("Close: " + currentItem.getCloseDate().format(dateFormatter));
        
        statusLabel.setText(currentItem.getStatus().name());
        statusLabel.getStyleClass().clear();
        statusLabel.getStyleClass().add("status-badge");
        statusLabel.getStyleClass().add(currentItem.getStatus().name().toLowerCase());
        
        statusComboBox.setValue(currentItem.getStatus().name());
        
        long daysLeft = currentItem.getDaysUntilClose();
        if (daysLeft > 0) {
            daysLeftLabel.setText(daysLeft + " hari lagi");
            daysLeftLabel.setStyle("-fx-text-fill: #00FF00;");
        } else if (daysLeft == 0) {
            daysLeftLabel.setText("HARI INI!");
            daysLeftLabel.setStyle("-fx-text-fill: #FF1493; -fx-font-weight: bold;");
        } else {
            daysLeftLabel.setText("SUDAH LEWAT");
            daysLeftLabel.setStyle("-fx-text-fill: #FF0000; -fx-font-weight: bold;");
        }
        
        try {
            int customerCount = customerDAO.countByItemId(currentItem.getId());
            int totalQty = variantDAO.getTotalQuantityByItem(currentItem.getId());
            double totalRevenue = customerDAO.getTotalPaymentByItem(currentItem.getId());
            
            currentItem.setTotalCustomers(customerCount);
            currentItem.setTotalQuantity(totalQty);
            
            totalCustomersLabel.setText(String.valueOf(customerCount));
            totalQuantityLabel.setText(String.valueOf(totalQty));
            totalRevenueLabel.setText(String.format("Rp %.0f", totalRevenue));
            
            double profit = currentItem.calculateProfit();
            double margin = currentItem.calculateMargin();
            
            profitLabel.setText(String.format("Rp %.0f", profit));
            marginLabel.setText(String.format("%.1f%%", margin));
            
            if (profit > 0) {
                profitLabel.setStyle("-fx-text-fill: #00FF00;");
            } else {
                profitLabel.setStyle("-fx-text-fill: #FF0000;");
            }
            
        } catch (SQLException e) {
            showError("Gagal load statistik", e.getMessage());
        }
    }
    
    private void loadCustomers() {
        try {
            List<Customer> customerList = customerDAO.findByItemId(currentItem.getId());
            customers.clear();
            customers.addAll(customerList);
            renderCustomerList();
            
        } catch (SQLException e) {
            showError("Gagal load customers", e.getMessage());
        }
    }
    
    private void loadVariants() {
        try {
            List<VariantDAO.VariantSummary> summaries = 
                variantDAO.getVariantSummaryByItem(currentItem.getId());
            renderVariantSummary(summaries);
            
        } catch (SQLException e) {
            showError("Gagal load variants", e.getMessage());
        }
    }
    
    private void renderCustomerList() {
        customerListContainer.getChildren().clear();
        
        if (customers.isEmpty()) {
            Label emptyLabel = new Label("Belum ada customer");
            emptyLabel.setStyle("-fx-text-fill: #888;");
            customerListContainer.getChildren().add(emptyLabel);
            return;
        }
        
        for (Customer customer : customers) {
            VBox card = createCustomerCard(customer);
            customerListContainer.getChildren().add(card);
        }
    }
    
    private VBox createCustomerCard(Customer customer) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: #3d3d3d; " +
                     "-fx-padding: 15; " +
                     "-fx-background-radius: 10; " +
                     "-fx-border-color: #555; " +
                     "-fx-border-radius: 10;");
        
        Label nameLabel = new Label("👤 " + customer.getName());
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Label addressLabel = new Label("📍 " + customer.getAddress());
        addressLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #ccc;");
        
        Label phoneLabel = new Label("📞 " + (customer.getPhone() != null ? customer.getPhone() : "-"));
        phoneLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #ccc;");
        
        Label paymentLabel = new Label(String.format("💰 %s - Rp %.0f", 
                                                     customer.getPaymentStatus(),
                                                     customer.getPaymentAmount()));
        paymentLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " +
                             (customer.isFullyPaid() ? "#00FF00" : "#FF1493") + ";");
        
        Label shippingLabel = new Label("🚚 " + customer.getShippingStatus().name().replace("_", " "));
        shippingLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #aaa;");
        
        try {
            List<Variant> customerVariants = variantDAO.findByCustomerId(customer.getId());
            if (!customerVariants.isEmpty()) {
                StringBuilder variantsText = new StringBuilder("📦 Variants: ");
                for (Variant v : customerVariants) {
                    variantsText.append(v.getVariantName())
                               .append(" (")
                               .append(v.getQuantity())
                               .append("), ");
                }
                Label variantLabel = new Label(variantsText.toString());
                variantLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #999;");
                card.getChildren().add(variantLabel);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        card.getChildren().addAll(nameLabel, addressLabel, phoneLabel, paymentLabel, shippingLabel);
        return card;
    }
    
    private void renderVariantSummary(List<VariantDAO.VariantSummary> summaries) {
        variantListContainer.getChildren().clear();
        
        if (summaries.isEmpty()) {
            Label emptyLabel = new Label("Belum ada varian");
            emptyLabel.setStyle("-fx-text-fill: #888;");
            variantListContainer.getChildren().add(emptyLabel);
            return;
        }
        
        for (VariantDAO.VariantSummary summary : summaries) {
            VBox card = new VBox(5);
            card.setStyle("-fx-background-color: #3d3d3d; " +
                         "-fx-padding: 12; " +
                         "-fx-background-radius: 8; " +
                         "-fx-border-color: #555; " +
                         "-fx-border-radius: 8;");
            
            Label variantLabel = new Label(summary.variantName);
            variantLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #FF1493;");
            
            Label qtyLabel = new Label(String.format("📦 %d items dari %d orders", 
                                                     summary.totalQuantity, 
                                                     summary.orderCount));
            qtyLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #ccc;");
            
            card.getChildren().addAll(variantLabel, qtyLabel);
            variantListContainer.getChildren().add(card);
        }
    }
    
    @FXML
    private void handleUpdateStatus() {
        String newStatusStr = statusComboBox.getValue();
        
        if (newStatusStr == null || newStatusStr.equals(currentItem.getStatus().name())) {
            showInfo("Status tidak berubah");
            return;
        }
        
        boolean confirm = showConfirm("Update Status", 
                                     "Yakin update status ke " + newStatusStr + "?");
        if (!confirm) return;
        
        try {
            PreOrderItem.Status newStatus = PreOrderItem.Status.valueOf(newStatusStr);
            boolean success = itemDAO.updateStatus(currentItem.getId(), newStatus);
            
            if (success) {
                currentItem.setStatus(newStatus);
                loadItemDetails();
                showInfo("Status berhasil diupdate ke " + newStatusStr);
            } else {
                showError("Gagal", "Gagal update status");
            }
            
        } catch (SQLException e) {
            showError("Error Database", e.getMessage());
        }
    }
    
    @FXML
    private void handleAddCustomer() {
        showAddCustomerDialog();
    }
    
    @FXML
    private void handleAddVariant() {
        if (customers.isEmpty()) {
            showError("Belum ada customer", 
                     "Tambah customer terlebih dahulu sebelum menambah varian");
            return;
        }
        showAddVariantDialog();
    }
    
    @FXML
    private void handleRefresh() {
        loadItemDetails();
        loadCustomers();
        loadVariants();
        showInfo("Data berhasil direfresh");
    }
    
    @FXML
    private void handleBack() {
        Stage stage = (Stage) itemNameLabel.getScene().getWindow();
        stage.close();
    }
    
    /**
     * FIXED: Pop-up muncul di tengah layar
     */
    private void showAddCustomerDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/add-cust-popup.fxml")
            );
            Parent root = loader.load();
            
            AddCustomerController controller = loader.getController();
            controller.setItemId(currentItem.getId());
            
            controller.setOnSaveCallback(() -> {
                loadCustomers();
                loadItemDetails();
                loadVariants();
            });
            
            Stage popupStage = new Stage();
            popupStage.setTitle("Tambah Customer - " + currentItem.getName());
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.setScene(new Scene(root));
            popupStage.setResizable(false);
            
            // FIX: Center popup on screen
            popupStage.centerOnScreen();
            
            popupStage.showAndWait();
            
        } catch (IOException e) {
            showError("Error", "Gagal membuka form tambah customer: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void showAddVariantDialog() {
        Dialog<Variant> dialog = new Dialog<>();
        dialog.setTitle("Tambah Varian");
        dialog.setHeaderText("Input varian barang untuk customer");
        
        ButtonType addButtonType = new ButtonType("Tambah", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        ComboBox<Customer> customerCombo = new ComboBox<>();
        customerCombo.setItems(customers);
        customerCombo.setPromptText("Pilih Customer");
        
        TextField variantField = new TextField();
        variantField.setPromptText("Nama Varian (e.g., Size L, Color Red)");
        
        Spinner<Integer> qtySpinner = new Spinner<>(1, 100, 1);
        
        grid.add(new Label("Customer:"), 0, 0);
        grid.add(customerCombo, 1, 0);
        grid.add(new Label("Varian:"), 0, 1);
        grid.add(variantField, 1, 1);
        grid.add(new Label("Quantity:"), 0, 2);
        grid.add(qtySpinner, 1, 2);
        
        dialog.getDialogPane().setContent(grid);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                Customer selectedCustomer = customerCombo.getValue();
                if (selectedCustomer == null) {
                    showError("Error", "Pilih customer terlebih dahulu");
                    return null;
                }
                
                Variant variant = new Variant();
                variant.setItemId(currentItem.getId());
                variant.setCustomerId(selectedCustomer.getId());
                variant.setVariantName(variantField.getText());
                variant.setQuantity(qtySpinner.getValue());
                
                return variant;
            }
            return null;
        });
        
        Optional<Variant> result = dialog.showAndWait();
        result.ifPresent(variant -> {
            try {
                int newId = variantDAO.create(variant);
                variant.setId(newId);
                loadVariants();
                loadItemDetails();
                showInfo("Varian berhasil ditambahkan");
            } catch (SQLException e) {
                showError("Database Error", e.getMessage());
            }
        });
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
    
    private boolean showConfirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}