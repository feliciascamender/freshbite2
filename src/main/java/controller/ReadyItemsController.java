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

/**
 * Controller untuk halaman Barang Ready
 * FIXED: Window size disesuaikan
 */
public class ReadyItemsController {
    
    @FXML private VBox itemListContainer;
    @FXML private Label totalReadyLabel;
    @FXML private Label totalCustomersLabel;
    @FXML private Label totalQuantityLabel;
    
    private ItemDAO itemDAO;
    private ObservableList<PreOrderItem> readyItems;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
    
    @FXML
    public void initialize() {
        itemDAO = new ItemDAO();
        readyItems = FXCollections.observableArrayList();
        loadReadyItems();
    }
    
    private void loadReadyItems() {
        try {
            List<PreOrderItem> items = itemDAO.findByStatus(PreOrderItem.Status.READY);
            readyItems.clear();
            readyItems.addAll(items);
            
            updateStatistics();
            renderItemCards();
            
        } catch (SQLException e) {
            showError("Gagal memuat data", e.getMessage());
        }
    }
    
    private void updateStatistics() {
        totalReadyLabel.setText(String.valueOf(readyItems.size()));
        
        int totalCustomers = readyItems.stream()
            .mapToInt(PreOrderItem::getTotalCustomers)
            .sum();
        
        int totalQuantity = readyItems.stream()
            .mapToInt(PreOrderItem::getTotalQuantity)
            .sum();
        
        totalCustomersLabel.setText(String.valueOf(totalCustomers));
        totalQuantityLabel.setText(String.valueOf(totalQuantity));
    }
    
    private void renderItemCards() {
        itemListContainer.getChildren().clear();
        
        if (readyItems.isEmpty()) {
            Label emptyLabel = new Label("Belum ada barang yang ready");
            emptyLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 14px; -fx-padding: 20px;");
            itemListContainer.getChildren().add(emptyLabel);
            return;
        }
        
        for (PreOrderItem item : readyItems) {
            VBox card = createItemCard(item);
            itemListContainer.getChildren().add(card);
        }
    }
    
    private VBox createItemCard(PreOrderItem item) {
        VBox card = new VBox(10);
        card.getStyleClass().add("item-card");
        
        Label nameLabel = new Label(item.getName());
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #00FF00;");
        
        Label infoLabel = new Label(String.format("🌏 %s | 🏪 %s", 
                                                  item.getCountry(), 
                                                  item.getStoreName()));
        infoLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #ccc;");
        
        Label statsLabel = new Label(String.format("👥 %d customer | 📦 %d items | 💰 Profit: Rp %.0f",
                                                   item.getTotalCustomers(),
                                                   item.getTotalQuantity(),
                                                   item.calculateProfit()));
        statsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #aaa;");
        
        Button detailBtn = new Button("Lihat Detail →");
        detailBtn.getStyleClass().add("btn-primary");
        detailBtn.setOnAction(e -> openDetailPage(item));
        
        card.getChildren().addAll(nameLabel, infoLabel, statsLabel, detailBtn);
        return card;
    }
    
    private void openDetailPage(PreOrderItem item) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/detail.fxml"));
            Parent root = loader.load();
            
            DetailController controller = loader.getController();
            controller.setItem(item);
            
            Stage stage = new Stage();
            stage.setTitle("Detail: " + item.getName());
            stage.setScene(new Scene(root, 900, 700));
            stage.show();
            
        } catch (IOException e) {
            showError("Gagal buka detail", e.getMessage());
        }
    }
    
    @FXML
    private void handleRefresh() {
        loadReadyItems();
        showInfo("Data berhasil direfresh");
    }
    
    /**
     * FIXED: Menggunakan window yang sama dengan ukuran yang konsisten
     */
    @FXML
    private void handleBackToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/dashboard.fxml")
            );
            Parent root = loader.load();

            Stage stage = (Stage) itemListContainer.getScene().getWindow();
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