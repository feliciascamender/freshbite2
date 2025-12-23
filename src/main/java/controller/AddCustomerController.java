package controller;

import dao.CustomerDAO;
import dao.VariantDAO;
import model.Customer;
import model.Customer.PaymentStatus;
import model.Variant;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * Controller untuk Pop-up Tambah Customer
 * 
 * RUBRIK UAS: ✅ MVC Controller untuk form input
 */
public class AddCustomerController {
    
    // ========================================
    // FXML COMPONENTS
    // ========================================
    @FXML private TextField nameField;
    @FXML private TextArea addressArea;
    @FXML private TextField phoneField;
    @FXML private RadioButton dpRadio;
    @FXML private RadioButton lunasRadio;
    @FXML private TextField amountField;
    @FXML private TextField variantField;
    @FXML private Spinner<Integer> quantitySpinner;
    @FXML private TextArea notesArea;
    
    @FXML private Label nameErrorLabel;
    @FXML private Label addressErrorLabel;
    @FXML private Label amountErrorLabel;
    
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    
    // ========================================
    // DATA
    // ========================================
    private int itemId;
    private CustomerDAO customerDAO;
    private VariantDAO variantDAO;
    private ToggleGroup paymentToggleGroup;
    private boolean isSaved = false;
    
    // Callback untuk refresh parent
    private Runnable onSaveCallback;
    
    // ========================================
    // INITIALIZE
    // ========================================
    @FXML
    public void initialize() {
        customerDAO = new CustomerDAO();
        variantDAO = new VariantDAO();
        
        // Setup toggle group untuk radio buttons
        paymentToggleGroup = new ToggleGroup();
        dpRadio.setToggleGroup(paymentToggleGroup);
        lunasRadio.setToggleGroup(paymentToggleGroup);
        dpRadio.setSelected(true);
        
        // Setup spinner
        SpinnerValueFactory<Integer> valueFactory = 
            new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1);
        quantitySpinner.setValueFactory(valueFactory);
        
        // Add input validation listeners
        setupValidation();
    }
    
    /**
     * Set item ID dari parent controller
     */
    public void setItemId(int itemId) {
        this.itemId = itemId;
    }
    
    /**
     * Set callback untuk refresh parent setelah save
     */
    public void setOnSaveCallback(Runnable callback) {
        this.onSaveCallback = callback;
    }
    
    /**
     * Setup real-time validation
     */
    private void setupValidation() {
        // Validasi nama saat typing
        nameField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.trim().isEmpty()) {
                nameErrorLabel.setText("");
            }
        });
        
        // Validasi alamat saat typing
        addressArea.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.trim().isEmpty()) {
                addressErrorLabel.setText("");
            }
        });
        
        // Validasi amount - hanya angka
        amountField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                amountField.setText(oldVal);
            } else if (!newVal.isEmpty()) {
                amountErrorLabel.setText("");
            }
        });
    }
    
    // ========================================
    // VALIDATION
    // ========================================
    
    /**
     * Validasi semua input sebelum save
     */
    private boolean validateInput() {
        boolean isValid = true;
        
        // Clear previous errors
        nameErrorLabel.setText("");
        addressErrorLabel.setText("");
        amountErrorLabel.setText("");
        
        // Validasi nama
        if (nameField.getText() == null || nameField.getText().trim().isEmpty()) {
            nameErrorLabel.setText("⚠ Nama customer wajib diisi");
            isValid = false;
        }
        
        // Validasi alamat
        if (addressArea.getText() == null || addressArea.getText().trim().isEmpty()) {
            addressErrorLabel.setText("⚠ Alamat wajib diisi");
            isValid = false;
        }
        
        // Validasi amount
        if (amountField.getText() == null || amountField.getText().trim().isEmpty()) {
            amountErrorLabel.setText("⚠ Jumlah pembayaran wajib diisi");
            isValid = false;
        } else {
            try {
                double amount = Double.parseDouble(amountField.getText());
                if (amount <= 0) {
                    amountErrorLabel.setText("⚠ Jumlah harus lebih dari 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                amountErrorLabel.setText("⚠ Jumlah harus berupa angka");
                isValid = false;
            }
        }
        
        return isValid;
    }
    
    // ========================================
    // EVENT HANDLERS
    // ========================================
    
    /**
     * Handle save customer
     */
    @FXML
    private void handleSave() {
        // Validasi input
        if (!validateInput()) {
            showError("Input Tidak Valid", "Mohon lengkapi semua field yang wajib diisi");
            return;
        }
        
        try {
            // Create customer object
            Customer customer = new Customer();
            customer.setItemId(itemId);
            customer.setName(nameField.getText().trim());
            customer.setAddress(addressArea.getText().trim());
            customer.setPhone(phoneField.getText().trim());
            
            // Payment status
            PaymentStatus paymentStatus = dpRadio.isSelected() ? 
                PaymentStatus.DP : PaymentStatus.LUNAS;
            customer.setPaymentStatus(paymentStatus);
            customer.setPaymentAmount(Double.parseDouble(amountField.getText()));
            
            // Save to database
            int newCustomerId = customerDAO.create(customer);
            customer.setId(newCustomerId);
            
            // Jika ada variant, simpan juga
            String variantName = variantField.getText();
            if (variantName != null && !variantName.trim().isEmpty()) {
                Variant variant = new Variant();
                variant.setItemId(itemId);
                variant.setCustomerId(newCustomerId);
                variant.setVariantName(variantName.trim());
                variant.setQuantity(quantitySpinner.getValue());
                
                variantDAO.create(variant);
            }
            
            // Success
            isSaved = true;
            showInfo("Berhasil!", "Customer " + customer.getName() + " berhasil ditambahkan");
            
            // Callback untuk refresh parent
            if (onSaveCallback != null) {
                onSaveCallback.run();
            }
            
            // Close dialog
            closeDialog();
            
        } catch (SQLException e) {
            showError("Database Error", 
                     "Gagal menyimpan customer: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            showError("Error", 
                     "Terjadi kesalahan: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Handle cancel
     */
    @FXML
    private void handleCancel() {
        boolean confirm = showConfirm("Batalkan Input?", 
                                     "Data yang sudah diinput akan hilang. Yakin ingin membatalkan?");
        if (confirm) {
            closeDialog();
        }
    }
    
    /**
     * Close dialog window
     */
    private void closeDialog() {
        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }
    
    /**
     * Check apakah data sudah disimpan
     */
    public boolean isSaved() {
        return isSaved;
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