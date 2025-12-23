package resello;

import dao.DatabaseConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main Application Entry Point
 * 
 * RUBRIK UAS:
 * ✅ JavaFX Application
 * ✅ Entry point untuk executable
 */
public class Main extends Application {
    
    @Override
    public void start(Stage primaryStage) throws Exception {
        // Test database connection
        System.out.println("===========================================");
        System.out.println("🚀 RESELLO - Sistem Manajemen Pre-Order");
        System.out.println("===========================================");
        
        DatabaseConnection dbConn = DatabaseConnection.getInstance();
        if (!dbConn.testConnection()) {
            System.err.println("❌ GAGAL KONEKSI DATABASE!");
            System.err.println("Pastikan MySQL sudah running dan database sudah dibuat.");
            System.exit(1);
        }
        
        System.out.println("✅ Database connection OK");
        System.out.println(dbConn.getDatabaseInfo());
        System.out.println("===========================================\n");
        
        // Load FXML
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/dashboard.fxml"));
        Parent root = loader.load();
        
        // Setup Scene
        Scene scene = new Scene(root, 1200, 800);
        
        // Setup Stage
        primaryStage.setTitle("Resello - Sistem Manajemen Pre-Order Reseller Internasional");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
        primaryStage.show();
        
        System.out.println("✅ Application started successfully\n");
    }
    
    @Override
    public void stop() {
        // Cleanup saat aplikasi ditutup
        System.out.println("\n🛑 Closing application...");
        DatabaseConnection.getInstance().closeConnection();
        System.out.println("✅ Application closed gracefully");
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}