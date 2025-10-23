package com.example.hmss.Controller;

import com.example.hmss.Main;
import com.example.hmss.model.Database;
import com.example.hmss.model.Guest;
import com.example.hmss.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    @FXML
    private void handleLogin() throws IOException {
        String username = usernameField.getText();
        String password = passwordField.getText();
        User user = Database.login(username, password);

        if (user == null) {
            errorLabel.setText("Invalid username or password.");
            return;
        }

        String dashboardFile = "";
        String dashboardTitle = "";
        switch (user.getRole()) {
            case "Manager":
                dashboardFile = "/com/example/hmss/admin-dashboard.fxml";
                dashboardTitle = "Admin Dashboard";
                break;
            case "Receptionist":
                dashboardFile = "/com/example/hmss/receptionist-dashboard.fxml";
                dashboardTitle = "Receptionist Dashboard";
                break;
            case "Guest":
                dashboardFile = "/com/example/hmss/guest-dashboard.fxml";
                dashboardTitle = "Guest Dashboard";
                break;
            case "Housekeeper":
                dashboardFile = "/com/example/hmss/housekeeper-dashboard.fxml";
                dashboardTitle = "Housekeeping Tasks";
                break;
            default:
                errorLabel.setText("Dashboard for " + user.getRole() + " not implemented yet.");
                return;
        }

        // Load the dashboard via FXMLLoader so we can set controller state when necessary
        FXMLLoader loader = new FXMLLoader(getClass().getResource(dashboardFile));
        Parent root = loader.load();

        // If the user is a guest, pass the logged-in guest to the controller
        if (user instanceof Guest) {
            Object controller = loader.getController();
            if (controller instanceof GuestDashboardController) {
                ((GuestDashboardController) controller).setLoggedInGuest((Guest) user);
            }
        }

        // Set the scene root on the current window (avoids needing a public primaryStage accessor)
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.getScene().setRoot(root);
        stage.setTitle(dashboardTitle);
    }
    @FXML
    private void switchToRegister() throws IOException {
        Main.changeScene("register-view.fxml", "HMS - Register");
    }

}
