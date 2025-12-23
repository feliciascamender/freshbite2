package controller;

import dao.ItemDAO;
import model.PreOrderItem;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Controller untuk form tambah item pre-order
 */
public class AddItemController {
    
    @FXML private TextField nameField;
    @FXML private ComboBox<String> countryCombo;
    @FXML private TextField storeField;
    @FXML private DatePicker openDatePicker;
    @FXML private DatePicker closeDatePicker;
    @FXML private TextField purchaseField;
    @FXML private TextField sellingField;
    
    @FXML private Label nameErrorLabel;
    @FXML private Label countryErrorLabel;
    @FXML private Label storeErrorLabel;
    @FXML private Label openDateErrorLabel;
    @FXML private Label closeDateErrorLabel;
    @FXML private Label purchaseErrorLabel;
    @FXML private Label sellingErrorLabel;
    
    @FXML private Label profitLabel;
    @FXML private Label marginLabel;
    
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    
    private ItemDAO itemDAO;
    private boolean isSaved = false;
    
    @FXML
    public void initialize() {
        itemDAO = new ItemDAO();
        
        // Setup country combo
        countryCombo.setItems(FXCollections.observableArrayList(
            "Korea Selatan", "Jepang", "China", "Thailand", 
            "Amerika Serikat", "Inggris", "Prancis", "Lainnya"
        ));
        
        // Setup validation
        setupValidation();
        
        // Setup profit calculation
        setupProfitCalculation();
    }
    
    private void setupValidation() {
        nameField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.trim().isEmpty()) {
                nameErrorLabel.setText("");
            }
        });
        
        purchaseField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                purchaseField.setText(oldVal);
            } else if (!newVal.isEmpty()) {
                purchaseErrorLabel.setText("");
            }
        });
        
        sellingField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                sellingField.setText(oldVal);
            } else if (!newVal.isEmpty()) {
                sellingErrorLabel.setText("");
            }
        });
    }
    
    private void setupProfitCalculation() {
        purchaseField.textProperty().addListener((obs, oldVal, newVal) -> calculateProfit());
        sellingField.textProperty().addListener((obs, oldVal, newVal) -> calculateProfit());
    }
    
    private void calculateProfit() {
        try {
            String purchaseStr = purchaseField.getText();
            String sellingStr = sellingField.getText();
            
            if (purchaseStr.isEmpty() || sellingStr.isEmpty()) {
                profitLabel.setText("Rp 0");
                marginLabel.setText("0%");
                return;
            }
            
            double purchase = Double.parseDouble(purchaseStr);
            double selling = Double.parseDouble(sellingStr);
            
            double profit = selling - purchase;
            double margin = purchase > 0 ? ((profit / purchase) * 100) : 0;
            
            profitLabel.setText(String.format("Rp %.0f", profit));
            marginLabel.setText(String.format("%.1f%%", margin));
            
            if (profit > 0) {
                profitLabel.setStyle("-fx-text-fill: #00FF00; -fx-font-weight: bold;");
                marginLabel.setStyle("-fx-text-fill: #00FF00;");
            } else {
                profitLabel.setStyle("-fx-text-fill: #FF0000; -fx-font-weight: bold;");
                marginLabel.setStyle("-fx-text-fill: #FF0000;");
            }
            
        } catch (NumberFormatException e) {
            profitLabel.setText("Rp 0");
            marginLabel.setText("0%");
        }
    }
    
    private boolean validateInput() {
        boolean isValid = true;
        
        // Clear previous errors
        nameErrorLabel.setText("");
        countryErrorLabel.setText("");
        storeErrorLabel.setText("");
        openDateErrorLabel.setText("");
        closeDateErrorLabel.setText("");
        purchaseErrorLabel.setText("");
        sellingErrorLabel.setText("");
        
        // Validate name
        if (nameField.getText() == null || nameField.getText().trim().isEmpty()) {
            nameErrorLabel.setText("⚠ Nama barang wajib diisi");
            isValid = false;
        }
        
        // Validate country
        if (countryCombo.getValue() == null) {
            countryErrorLabel.setText("⚠ Pilih negara asal");
            isValid = false;
        }
        
        // Validate store
        if (storeField.getText() == null || storeField.getText().trim().isEmpty()) {
            storeErrorLabel.setText("⚠ Nama toko wajib diisi");
            isValid = false;
        }
        
        // Validate dates
        if (openDatePicker.getValue() == null) {
            openDateErrorLabel.setText("⚠ Pilih tanggal buka pre-order");
            isValid = false;
        }
        
        if (closeDatePicker.getValue() == null) {
            closeDateErrorLabel.setText("⚠ Pilih tanggal tutup pre-order");
            isValid = false;
        }
        
        if (openDatePicker.getValue() != null && closeDatePicker.getValue() != null) {
            if (!closeDatePicker.getValue().isAfter(openDatePicker.getValue())) {
                closeDateErrorLabel.setText("⚠ Close date harus setelah open date");
                isValid = false;
            }
        }
        
        // Validate purchase price
        if (purchaseField.getText() == null || purchaseField.getText().trim().isEmpty()) {
            purchaseErrorLabel.setText("⚠ Harga beli wajib diisi");
            isValid = false;
        } else {
            try {
                double purchase = Double.parseDouble(purchaseField.getText());
                if (purchase <= 0) {
                    purchaseErrorLabel.setText("⚠ Harga harus lebih dari 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                purchaseErrorLabel.setText("⚠ Harga harus berupa angka");
                isValid = false;
            }
        }
        
        // Validate selling price
        if (sellingField.getText() == null || sellingField.getText().trim().isEmpty()) {
            sellingErrorLabel.setText("⚠ Harga jual wajib diisi");
            isValid = false;
        } else {
            try {
                double selling = Double.parseDouble(sellingField.getText());
                if (selling <= 0) {
                    sellingErrorLabel.setText("⚠ Harga harus lebih dari 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                sellingErrorLabel.setText("⚠ Harga harus berupa angka");
                isValid = false;
            }
        }
        
        return isValid;
    }
    
    @FXML
    private void handleSave() {
        if (!validateInput()) {
            showError("Input Tidak Valid", "Mohon lengkapi semua field yang wajib diisi");
            return;
        }
        
        try {
            PreOrderItem item = new PreOrderItem();
            item.setName(nameField.getText().trim());
            item.setCountry(countryCombo.getValue());
            item.setStoreName(storeField.getText().trim());
            item.setOpenDate(openDatePicker.getValue());
            item.setCloseDate(closeDatePicker.getValue());
            item.setStatus(PreOrderItem.Status.PRE_ORDER);
            item.setPurchasePrice(Double.parseDouble(purchaseField.getText()));
            item.setSellingPrice(Double.parseDouble(sellingField.getText()));
            
            int newId = itemDAO.create(item);
            item.setId(newId);
            
            isSaved = true;
            showInfo("Berhasil!", "Item " + item.getName() + " berhasil ditambahkan");
            
            closeDialog();
            
        } catch (SQLException e) {
            showError("Database Error", "Gagal menyimpan item: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            showError("Error", "Terjadi kesalahan: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleCancel() {
        boolean confirm = showConfirm("Batalkan Input?", 
                                     "Data yang sudah diinput akan hilang. Yakin ingin membatalkan?");
        if (confirm) {
            closeDialog();
        }
    }
    
    private void closeDialog() {
        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }
    
    public boolean isSaved() {
        return isSaved;
    }
    
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }
    
    private boolean showConfirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        return alert.showAndWait()
                   .filter(response -> response == ButtonType.OK)
                   .isPresent();
    }
}