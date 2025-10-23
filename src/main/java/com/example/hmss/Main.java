package com.example.hmss;

import com.example.hmss.model.Database;
import com.example.hmss.model.FileDatabase;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;

public class Main extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        FileDatabase.loadData(); // Load all data from files on startup

        primaryStage = stage;
        // We will create login-view.fxml next
        URL fxmlUrl = getClass().getResource("login-view.fxml");
        Parent root = FXMLLoader.load(fxmlUrl);

        Scene scene = new Scene(root, 800, 600);
        stage.setTitle("HMS - Login");
        stage.setScene(scene);
        stage.show();
        // --- ADD THIS SHUTDOWN HOOK ---
        primaryStage.setOnCloseRequest(event -> {
            System.out.println("Application is closing. Saving data...");
            FileDatabase.saveAllData();
        });
    }

    public static void changeScene(String fxmlFile, String title) throws IOException {
        URL fxmlUrl = Main.class.getResource(fxmlFile);
        Parent pane = FXMLLoader.load(fxmlUrl);
        primaryStage.getScene().setRoot(pane);
        primaryStage.setTitle(title);
    }

    public static void main(String[] args) {
        try {
            Class.forName("com.example.hmss.model.Database");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        launch(args);
    }
}
