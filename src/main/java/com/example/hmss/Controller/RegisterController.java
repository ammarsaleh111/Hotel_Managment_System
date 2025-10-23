package com.example.hmss.Controller;

import com.example.hmss.Main;
import com.example.hmss.model.Database;
import com.example.hmss.model.FileDatabase;
import com.example.hmss.model.Guest;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class RegisterController {

    @FXML
    private TextField fullNameField;
    @FXML
    private TextField usernameField;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;
    @FXML
    private TextField balanceField; // new

    @FXML
    private void handleRegister( ) {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String fullName = fullNameField.getText();
        String email = emailField.getText();
        String balanceText = (balanceField != null) ? balanceField.getText().trim() : "";

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
            showError("All fields are required.");
            return;
        }

        if (Database.users.containsKey(username)) {
            showError("Username already exists. Please choose another.");
            return;
        }

        double initialBalance = 0.0;
        if (!balanceText.isEmpty()) {
            try {
                initialBalance = Double.parseDouble(balanceText);
                if (initialBalance < 0) {
                    showError("Initial balance cannot be negative.");
                    return;
                }
            } catch (NumberFormatException e) {
                showError("Invalid balance format. Use numbers like 200 or 200.0");
                return;
            }
        }

        // Create a new Guest using the existing 4-arg constructor
        Guest newGuest = new Guest(username, password, fullName, email);
        // Deposit the initial balance if provided
        if (initialBalance > 0) {
            newGuest.getWallet().deposit(initialBalance);
        }

        // Add to the database
        Database.users.put(username, newGuest);

        // --- SAVE TO FILE IMMEDIATELY ---
        FileDatabase.saveAllData();

        // Registration successful, switch to login screen
        try {
            switchToLogin();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void switchToLogin() throws IOException {
        Main.changeScene("login-view.fxml", "HMS - Login");
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
