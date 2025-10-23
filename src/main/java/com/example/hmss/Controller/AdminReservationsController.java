package com.example.hmss.Controller;

import com.example.hmss.model.Database;
import com.example.hmss.model.Reservation;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class AdminReservationsController implements Initializable {

    @FXML
    private DatePicker fromDate;
    @FXML
    private DatePicker toDate;
    @FXML
    private Label totalRevenueLabel;
    @FXML
    private TableView<Reservation> reservationsTable;

    private final ObservableList<Reservation> allReservations = Database.getAllReservations();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupTableColumns();
        handleClearFilter(); // Load all data initially
    }

    private void setupTableColumns() {
        TableColumn<Reservation, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("reservationId"));
        TableColumn<Reservation, String> guestCol = new TableColumn<>("Guest");
        guestCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getGuest().getFullName()));
        TableColumn<Reservation, String> roomCol = new TableColumn<>("Room");
        roomCol.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getRoom().getRoomNumber())));
        TableColumn<Reservation, String> checkInCol = new TableColumn<>("Check-In");
        checkInCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCheckInDate().toString()));
        TableColumn<Reservation, String> checkOutCol = new TableColumn<>("Check-Out");
        checkOutCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCheckOutDate().toString()));
        TableColumn<Reservation, Double> costCol = new TableColumn<>("Total Cost");
        costCol.setCellValueFactory(new PropertyValueFactory<>("totalCost"));
        reservationsTable.getColumns().setAll(idCol, guestCol, roomCol, checkInCol, checkOutCol, costCol);
    }

    @FXML
    private void handleApplyFilter() {
        LocalDate startDate = fromDate.getValue();
        LocalDate endDate = toDate.getValue();

        if (startDate == null || endDate == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please select both From and To dates.");
            alert.showAndWait();
            return;
        }

        if (startDate.isAfter(endDate)) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Start date must be before or equal to End date.");
            alert.showAndWait();
            return;
        }

        ObservableList<Reservation> filteredList = allReservations.stream()
                .filter(res -> {
                    // include reservations that overlap the selected date range
                    LocalDate checkIn = res.getCheckInDate();
                    LocalDate checkOut = res.getCheckOutDate();
                    return !(checkOut.isBefore(startDate) || checkIn.isAfter(endDate));
                })
                .collect(Collectors.toCollection(FXCollections::observableArrayList));

        updateView(filteredList);
    }

    @FXML
    private void handleClearFilter() {
        fromDate.setValue(null);
        toDate.setValue(null);
        updateView(allReservations);
    }

    private void updateView(ObservableList<Reservation> list) {
        reservationsTable.setItems(list);
        double totalRevenue = list.stream().mapToDouble(Reservation::getTotalCost).sum();
        totalRevenueLabel.setText(String.format("$%.2f", totalRevenue));
    }
}
