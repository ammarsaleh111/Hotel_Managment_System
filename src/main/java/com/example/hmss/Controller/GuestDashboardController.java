package com.example.hmss.Controller;

import com.example.hmss.Main;
import com.example.hmss.model.Guest;
import com.example.hmss.model.Reservation;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.util.Callback;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ResourceBundle;

public class GuestDashboardController implements Initializable {

    @FXML
    private StackPane contentArea;
    @FXML
    private Button findRoomButton, myBookingsButton;
    @FXML
    private Label balanceLabel; // new

    private Button selectedButton;
    private Guest loggedInGuest;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Do not assume a guest here; the real logged-in guest should be set via setLoggedInGuest
    }

    // Public setter used by the LoginController to inject the real logged-in guest
    public void setLoggedInGuest(Guest guest) {
        this.loggedInGuest = guest;
        // After the real guest is set, show the default Find Room view with the correct guest
        refreshBalance();
        showFindRoomView();
    }

    // Call to update balance label from child controllers after wallet changes
    public void refreshBalance() {
        if (balanceLabel != null && loggedInGuest != null) {
            balanceLabel.setText(String.format("Balance: $%.2f", loggedInGuest.getWallet().getBalance()));
        }
    }

    @FXML
    private void showFindRoomView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/hmss/guest-find-room.fxml"));
            Node view = loader.load();
            GuestFindRoomController controller = loader.getController();
            controller.setLoggedInGuest(loggedInGuest); // Pass guest info
            // Try to call setParentController if available (use reflection to avoid static resolution problems)
            try {
                Object ctrl = loader.getController();
                for (java.lang.reflect.Method m : ctrl.getClass().getMethods()) {
                    if (m.getName().equals("setParentController") && m.getParameterCount() == 1) {
                        m.invoke(ctrl, this);
                        break;
                    }
                }
            } catch (Exception ignore) {
                // If reflection invocation fails, it's non-fatal — parent refresh won't be wired but view still loads
            }
            switchView(view);
            setSelectedButton(findRoomButton);
            refreshBalance();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void showMyBookingsView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/hmss/generic-table-view.fxml"));
            Node view = loader.load();
            GenericTableViewController<Reservation> controller = loader.getController();
            controller.setData(FXCollections.observableArrayList(loggedInGuest.getBookingHistory()), "My Bookings");

            // Add a Cancel action column so the guest can cancel their own reservations
            TableView<Reservation> table = controller.getTableView();

            // If an action column already exists (by id), do not add another
            boolean hasAction = table.getColumns().stream().anyMatch(c -> "guestActionCol".equals(c.getId()));
            if (!hasAction) {
                TableColumn<Reservation, Void> actionCol = new TableColumn<>("Action");
                actionCol.setId("guestActionCol");

                actionCol.setCellFactory(new Callback<TableColumn<Reservation, Void>, TableCell<Reservation, Void>>() {
                    @Override
                    public TableCell<Reservation, Void> call(final TableColumn<Reservation, Void> param) {
                        return new TableCell<Reservation, Void>() {
                            private final Button btn = new Button("Cancel");

                            {
                                btn.setOnAction(event -> {
                                    Reservation res = getTableView().getItems().get(getIndex());
                                    // Ask for confirmation
                                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                                    confirm.setTitle("Confirm Cancellation");
                                    confirm.setHeaderText(null);
                                    confirm.setContentText("Are you sure you want to cancel reservation " + res.getReservationId() + "? This can only be done within 24 hours of booking.");
                                    if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                                        return; // user aborted
                                    }

                                    try {
                                        // Attempt cancellation (Guest.cancelReservation enforces 24-hour rule)
                                        loggedInGuest.cancelReservation(res);
                                        // Refresh the displayed bookings
                                        table.setItems(FXCollections.observableArrayList(loggedInGuest.getBookingHistory()));
                                        // Refresh balance display after refund
                                        refreshBalance();
                                        showInfo("Cancellation successful. Refund has been applied to your wallet.");
                                    } catch (Exception ex) {
                                        showError(ex.getMessage());
                                    }
                                });
                            }

                            @Override
                            protected void updateItem(Void item, boolean empty) {
                                super.updateItem(item, empty);
                                if (empty) {
                                    setGraphic(null);
                                } else {
                                    Reservation res = getTableView().getItems().get(getIndex());
                                    // disable button if cancellation window (24 hours from creation) has passed
                                    boolean cancellable;
                                    try {
                                        LocalDateTime created = res.getCreatedAt();
                                        java.time.Duration dur = java.time.Duration.between(created, LocalDateTime.now());
                                        cancellable = dur.toHours() <= 24;
                                    } catch (Exception e) {
                                        cancellable = false;
                                    }
                                    btn.setDisable(!cancellable);
                                    if (!cancellable) {
                                        btn.setTooltip(new Tooltip("Cannot cancel: cancellation window (24h) has passed"));
                                    } else {
                                        btn.setTooltip(new Tooltip("Cancel this reservation and receive a refund"));
                                    }
                                    setGraphic(btn);
                                }
                            }
                        };
                    }
                });

                table.getColumns().add(actionCol);
            }

            switchView(view);
            setSelectedButton(myBookingsButton);
            refreshBalance();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void switchView(Node newView) {
        contentArea.getChildren().setAll(newView);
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

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Cancellation Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleLogout() throws IOException {
        Main.changeScene("login-view.fxml", "HMS - Login");
    }
}
