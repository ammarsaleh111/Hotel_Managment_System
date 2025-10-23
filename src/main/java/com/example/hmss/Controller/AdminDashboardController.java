package com.example.hmss.Controller;

import com.example.hmss.Main;
import com.example.hmss.model.Database;
import com.example.hmss.model.Room;
import com.example.hmss.model.User;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URL;
import java.util.ResourceBundle;

public class AdminDashboardController implements Initializable {

    @FXML
    private StackPane contentArea;
    @FXML
    private Button dashboardButton, reservationsButton, staffButton;

    private Node dashboardView, reservationsView, staffView;
    private Button selectedButton;

    // Keep the startup load exception (if any) so we can log it once
    private Exception reservationsLoadException;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle ) {
        try {
            // Pre-load all the views
            dashboardView = createDashboardView();

            // Try to preload the dedicated reservations view so any load-time errors occur at startup
            try {
                FXMLLoader resLoader = new FXMLLoader(getClass().getResource("/com/example/hmss/admin-reservations-view.fxml"));
                reservationsView = resLoader.load();
            } catch (Exception e) {
                // Store the exception for debugging/logging and fall back to the generic table
                reservationsLoadException = e;
                reservationsView = createTableView(Database.getAllReservations(), "All Reservations");
                // Log the stacktrace to console for developers
                StringWriter sw = new StringWriter();
                e.printStackTrace(new PrintWriter(sw));
                System.err.println("Warning: failed to preload admin-reservations-view.fxml. Falling back to generic reservations view.\n" + sw.toString());
            }

            staffView = createTableView(Database.getAllUsers(), "All Staff");

            // Set the initial view
            contentArea.getChildren().add(dashboardView);
            setSelectedButton(dashboardButton);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void showDashboardView() {
        switchView(dashboardView);
        setSelectedButton(dashboardButton);
    }

    @FXML
    private void showReservationsView() {
        // If preloading failed earlier, try to load again lazily (in case resources become available)
        if (reservationsLoadException != null) {
            try {
                FXMLLoader resLoader = new FXMLLoader(getClass().getResource("/com/example/hmss/admin-reservations-view.fxml"));
                Node loaded = resLoader.load();
                reservationsView = loaded;
                // Clear the previous exception since reload succeeded
                reservationsLoadException = null;
            } catch (Exception e) {
                // Still failing: log and continue using the fallback. Do not show a UI Alert to the user.
                StringWriter sw = new StringWriter();
                e.printStackTrace(new PrintWriter(sw));
                System.err.println("Info: retry to preload admin-reservations-view.fxml failed. Using fallback.\n" + sw.toString());
            }
        }

        switchView(reservationsView);
        setSelectedButton(reservationsButton);
    }

    // ... inside AdminDashboardController class ...

    @FXML
    private void showStaffView() {
        try {
            // Load the generic FXML, but we will configure the table manually.
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/hmss/generic-table-view.fxml"));
            staffView = loader.load();
            GenericTableViewController<User> controller = loader.getController();

            // --- THIS IS THE FIX ---
            // 1. Get the TableView object from the generic controller.
            TableView<User> userTable = controller.getTableView();
            userTable.getColumns().clear(); // Clear any auto-generated columns

            // 2. Define the columns we want to see, which are common to ALL users.
            TableColumn<User, String> usernameCol = new TableColumn<>("Username");
            usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));

            TableColumn<User, String> fullNameCol = new TableColumn<>("Full Name");
            fullNameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));

            TableColumn<User, String> emailCol = new TableColumn<>("Email");
            emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

            TableColumn<User, String> roleCol = new TableColumn<>("Role");
            roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));

            // 3. Add our manually created columns to the table.
            userTable.getColumns().addAll(usernameCol, fullNameCol, emailCol, roleCol);

            // 4. Set the items for the table.
            userTable.setItems(Database.getAllUsers());

            // 5. Set the title.
            controller.setTitle("All System Users");
            // --- END OF FIX ---

            switchView(staffView);
            setSelectedButton(staffButton);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

// ... rest of the file ...

    private void switchView(Node newView) {
        if (!contentArea.getChildren().contains(newView)) {
            contentArea.getChildren().add(newView);
        }
        contentArea.getChildren().setAll(newView);
        newView.toFront();
        FadeTransition ft = new FadeTransition(Duration.millis(300), newView);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    private void setSelectedButton(Button button) {
        if (selectedButton != null) {
            selectedButton.getStyleClass().remove("sidebar-button-selected");
            selectedButton.getStyleClass().add("sidebar-button");
        }
        button.getStyleClass().add("sidebar-button-selected");
        selectedButton = button;
    }

    private Node createDashboardView() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/hmss/admin-dashboard-main.fxml"));
        Node view = loader.load();
        AdminDashboardMainController controller = loader.getController();
        controller.setAdminDashboardController(this); // Link controllers
        return view;
    }

    private <T> Node createTableView(ObservableList<T> items, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/hmss/generic-table-view.fxml"));
        Node view = loader.load();
        GenericTableViewController<T> controller = loader.getController();
        controller.setData(items, title);
        return view;
    }

    public void openAddRoomDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/hmss/add-room-view.fxml"));
            Parent root = loader.load();
            AddRoomController addRoomController = loader.getController();
            addRoomController.setAdminDashboardController(this);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Add New Room");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void refreshDashboard() {
        try {
            dashboardView = createDashboardView();
            switchView(dashboardView);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() throws IOException {
        Main.changeScene("login-view.fxml", "HMS - Login");
    }
}
