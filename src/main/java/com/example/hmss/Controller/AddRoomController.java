package com.example.hmss.Controller;

import com.example.hmss.model.Database;
import com.example.hmss.model.Manager;
import com.example.hmss.model.Room;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class AddRoomController implements Initializable {

    @FXML
    private TextField roomNumberField;
    @FXML
    private ComboBox<Room.RoomType> roomTypeCombo;
    @FXML
    private TextField priceField;
    @FXML
    private Label errorLabel;

    private AdminDashboardController adminDashboardController;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle ) {
        roomTypeCombo.getItems().addAll(Room.RoomType.values());
    }

    // This method allows the AdminDashboardController to pass a reference to itself
    public void setAdminDashboardController(AdminDashboardController adminDashboardController) {
        this.adminDashboardController = adminDashboardController;
    }

    @FXML
    private void saveRoom() {
        try {
            int roomNumber = Integer.parseInt(roomNumberField.getText());
            Room.RoomType roomType = roomTypeCombo.getValue();
            double price = Double.parseDouble(priceField.getText());

            if (roomType == null) {
                errorLabel.setText("Please select a room type.");
                return;
            }

            // We need a Manager instance to call the addRoom method.
            // For simplicity, we'll get the 'admin' user from the database.
            Manager manager = (Manager) Database.users.get("admin");
            if (manager != null) {
                manager.addRoom(roomNumber, roomType, price);

                // Refresh the table in the admin dashboard
                if (adminDashboardController != null) {
                    adminDashboardController.refreshDashboard();
                }

                // Close the pop-up window
                Stage stage = (Stage) roomNumberField.getScene().getWindow();
                stage.close();
            } else {
                errorLabel.setText("Error: Admin user not found.");
            }

        } catch (NumberFormatException e) {
            errorLabel.setText("Invalid input. Please check room number and price.");
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        }
    }
}
