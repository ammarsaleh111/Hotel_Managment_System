package com.example.hmss.Controller;

import com.example.hmss.Main;
import com.example.hmss.model.Database;
import com.example.hmss.model.Guest;
import com.example.hmss.model.Receptionist;
import com.example.hmss.model.Reservation;
import javafx.animation.FadeTransition;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import javafx.util.Callback;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class ReceptionistDashboardController implements Initializable {

    @FXML
    private StackPane contentArea;
    @FXML
    private Button reservationsButton, guestsButton;

    private Button selectedButton;
    private Node reservationsView;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle ) {
        showReservationsView(); // Show reservations by default
    }

    @FXML
    private void showReservationsView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/hmss/generic-table-view.fxml"));
            reservationsView = loader.load();
            GenericTableViewController<Reservation> controller = loader.getController();

            // Custom setup for Reservations table with action button
            setupReservationsTable(controller.getTableView());
            controller.setTitle("All Reservations");

            switchView(reservationsView);
            setSelectedButton(reservationsButton);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void showGuestsView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/hmss/generic-table-view.fxml"));
            Node guestsView = loader.load();
            GenericTableViewController<Guest> controller = loader.getController();
            ObservableList<Guest> guests = FXCollections.observableArrayList(
                    Database.getAllUsers().stream()
                            .filter(user -> user instanceof Guest)
                            .map(user -> (Guest) user)
                            .collect(Collectors.toList())
            );
            controller.setData(guests, "All Guests");
            switchView(guestsView);
            setSelectedButton(guestsButton);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setupReservationsTable(TableView<Reservation> tableView) {
        tableView.getColumns().clear();

        TableColumn<Reservation, String> colResId = new TableColumn<>("ID");
        colResId.setCellValueFactory(new PropertyValueFactory<>("reservationId"));

        TableColumn<Reservation, String> colGuestName = new TableColumn<>("Guest");
        colGuestName.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getGuest().getFullName()));

        TableColumn<Reservation, Integer> colRoomNum = new TableColumn<>("Room");
        colRoomNum.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getRoom().getRoomNumber()).asObject());

        TableColumn<Reservation, LocalDate> colCheckIn = new TableColumn<>("Check-in");
        colCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));

        TableColumn<Reservation, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().isCheckedIn() ? "Checked-In" : "Confirmed"));

        TableColumn<Reservation, Void> colAction = new TableColumn<>("Action");
        colAction.setCellFactory(getActionButtonCellFactory());

        tableView.getColumns().addAll(colResId, colGuestName, colRoomNum, colCheckIn, colStatus, colAction);
        tableView.setItems(Database.getAllReservations());
    }

    private Callback<TableColumn<Reservation, Void>, TableCell<Reservation, Void>> getActionButtonCellFactory() {
        return new Callback<>() {
            @Override
            public TableCell<Reservation, Void> call(final TableColumn<Reservation, Void> param) {
                return new TableCell<>() {
                    private final Button btn = new Button();

                    {
                        btn.setOnAction(event -> {
                            Reservation reservation = getTableView().getItems().get(getIndex());
                            Receptionist receptionist = (Receptionist) Database.users.get("rec");
                            if (receptionist != null) {
                                try {
                                    if (reservation.isCheckedIn()) {
                                        receptionist.checkOut(reservation);
                                    } else {
                                        receptionist.checkIn(reservation);
                                    }
                                    getTableView().refresh();
                                } catch (IllegalStateException e) {
                                    new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
                                }
                            }
                        });
                    }

                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            Reservation res = getTableView().getItems().get(getIndex());
                            if (res.isCheckedIn()) {
                                btn.setText("Check-Out");
                                btn.setStyle("-fx-background-color: #FF8A80;");
                                btn.setDisable(false);
                            } else {
                                btn.setText("Check-In");
                                btn.setStyle("-fx-background-color: #B9F6CA;");
                                // Can only check-in on the day of the reservation
                                btn.setDisable(!res.getCheckInDate().isEqual(LocalDate.now()));
                            }
                            setGraphic(btn);
                        }
                    }
                };
            }
        };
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

    @FXML
    private void handleLogout() throws IOException {
        Main.changeScene("login-view.fxml", "HMS - Login");
    }
}
