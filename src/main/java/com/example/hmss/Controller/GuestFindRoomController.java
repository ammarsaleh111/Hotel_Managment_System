package com.example.hmss.Controller;

import com.example.hmss.model.Database;
import com.example.hmss.model.Guest;
import com.example.hmss.model.Reservation;
import com.example.hmss.model.Room;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class GuestFindRoomController implements Initializable {

    @FXML
    private Label welcomeLabel;
    @FXML
    private DatePicker checkInPicker;
    @FXML
    private DatePicker checkOutPicker;
    @FXML
    private ComboBox<Room.RoomType> roomTypeCombo;
    @FXML
    private FlowPane availableRoomsPane;

    private Guest loggedInGuest;
    private GuestDashboardController parentController; // new

    public void setLoggedInGuest(Guest guest ) {
        this.loggedInGuest = guest;
        welcomeLabel.setText("Welcome, " + guest.getFullName() + "!");
    }

    // setter so parent dashboard can be passed in and refreshed after booking
    public void setParentController(GuestDashboardController parent) {
        this.parentController = parent;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        checkInPicker.setValue(LocalDate.now());
        checkOutPicker.setValue(LocalDate.now().plusDays(1));
        roomTypeCombo.getItems().addAll(Room.RoomType.values());
        handleSearch();
    }

    @FXML
    private void handleSearch() {
        LocalDate checkIn = checkInPicker.getValue();
        LocalDate checkOut = checkOutPicker.getValue();
        Room.RoomType type = roomTypeCombo.getValue();

        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            showError("Invalid date range. Check-out must be after check-in.");
            return;
        }

        List<Room> availableRooms = Database.findAvailableRooms(checkIn, checkOut, type);
        displayRooms(availableRooms);
    }

    private void displayRooms(List<Room> rooms) {
        availableRoomsPane.getChildren().clear();
        if (rooms.isEmpty()) {
            availableRoomsPane.getChildren().add(new Label("No available rooms match your criteria."));
            return;
        }

        int delay = 0;
        for (Room room : rooms) {
            VBox roomCard = createRoomCard(room);
            availableRoomsPane.getChildren().add(roomCard);

            FadeTransition ft = new FadeTransition(Duration.millis(500), roomCard);
            ft.setFromValue(0.0);
            ft.setToValue(1.0);
            ft.setDelay(Duration.millis(delay));
            ft.play();
            delay += 100;
        }
    }

    private VBox createRoomCard(Room room) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.getStyleClass().add("card");
        card.setPrefWidth(250);

        Label roomNumber = new Label("Room " + room.getRoomNumber());
        roomNumber.setFont(new Font("Arial Bold", 18));
        Label roomType = new Label(room.getType().toString());
        roomType.setFont(new Font("Arial", 14));
        Label price = new Label(String.format("$%.2f / night", room.getPricePerNight()));
        price.setStyle("-fx-text-fill: #555555;");

        Button bookButton = new Button("Book Now");
        bookButton.getStyleClass().add("login-button");
        bookButton.setOnAction(event -> handleBooking(room));

        card.getChildren().addAll(roomNumber, roomType, price, bookButton);
        return card;
    }

    private void handleBooking(Room room) {
        try {
            LocalDate checkIn = checkInPicker.getValue();
            LocalDate checkOut = checkOutPicker.getValue();

            if (loggedInGuest == null) {
                showError("Error: Logged-in guest not found.");
                return;
            }

            Reservation reservation = loggedInGuest.bookReservation(room, checkIn, checkOut);
            showSuccess("Booking successful! Reservation ID: " + reservation.getReservationId());

            // Refresh the search results as this room is now booked for these dates
            handleSearch();

            // Refresh balance in parent dashboard (so wallet is updated immediately)
            if (parentController != null) {
                parentController.refreshBalance();
            }

        } catch (IllegalStateException | IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Booking Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
