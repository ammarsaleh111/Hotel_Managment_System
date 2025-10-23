package com.example.hmss.Controller;

import com.example.hmss.Main;
import com.example.hmss.model.Database;
import com.example.hmss.model.Housekeeper;
import com.example.hmss.model.Room;
import javafx.collections.FXCollections;
import javafx.collections.MapChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class HousekeeperDashboardController implements Initializable {

    @FXML
    private Label welcomeLabel;
    @FXML
    private TableView<Room> cleaningTasksTable;

    private Housekeeper loggedInHousekeeper;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle ) {
        // In a real app, you'd get this from the login screen.
        this.loggedInHousekeeper = (Housekeeper) Database.users.get("hk");
        if (loggedInHousekeeper != null) {
            welcomeLabel.setText("Welcome, " + loggedInHousekeeper.getFullName() + "!");
        }

        setupTableColumns();
        refreshList();

        // Refresh when the rooms map changes
        Database.rooms.addListener((MapChangeListener<Integer, Room>) change -> refreshList());
    }

    private void setupTableColumns() {
        TableColumn<Room, Integer> roomNumCol = new TableColumn<>("Room No.");
        roomNumCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));

        TableColumn<Room, Room.RoomType> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<Room, Room.RoomStatus> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<Room, Room.RoomCondition> conditionCol = new TableColumn<>("Condition");
        conditionCol.setCellValueFactory(new PropertyValueFactory<>("condition"));

        TableColumn<Room, Void> actionCol = new TableColumn<>("Action");
        actionCol.setCellFactory(new Callback<TableColumn<Room, Void>, TableCell<Room, Void>>() {
            @Override
            public TableCell<Room, Void> call(final TableColumn<Room, Void> param) {
                return new TableCell<Room, Void>() {
                    private final Button btn = new Button();

                    {
                        btn.setOnAction(event -> {
                            Room room = getTableView().getItems().get(getIndex());
                            handleAction(room);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            Room room = getTableView().getItems().get(getIndex());
                            if (room.getCondition() == Room.RoomCondition.NEEDS_CLEANING) {
                                btn.setText("Start Cleaning");
                                btn.setDisable(false);
                            } else if (room.getCondition() == Room.RoomCondition.IN_SERVICE) {
                                btn.setText("Mark Cleaned");
                                btn.setDisable(false);
                            } else {
                                btn.setText("—");
                                btn.setDisable(true);
                            }
                            setGraphic(btn);
                        }
                    }
                };
            }
        });

        cleaningTasksTable.getColumns().setAll(roomNumCol, typeCol, statusCol, conditionCol, actionCol);
    }

    private void handleAction(Room room) {
        if (room.getCondition() == Room.RoomCondition.NEEDS_CLEANING) {
            // Start cleaning: mark IN_SERVICE, keep status MAINTENANCE (unavailable)
            room.setCondition(Room.RoomCondition.IN_SERVICE);
            room.setStatus(Room.RoomStatus.MAINTENANCE);
            showInfo("Started cleaning for room " + room.getRoomNumber());
        } else if (room.getCondition() == Room.RoomCondition.IN_SERVICE) {
            // Mark cleaned: set CLEAN and make room AVAILABLE again
            room.setCondition(Room.RoomCondition.CLEAN);
            room.setStatus(Room.RoomStatus.AVAILABLE);
            showInfo("Room " + room.getRoomNumber() + " marked cleaned and available.");
        }
        refreshList();
    }

    private void refreshList() {
        ObservableList<Room> list = FXCollections.observableArrayList(
                Database.rooms.values().stream()
                        .filter(r -> r.getCondition() == Room.RoomCondition.NEEDS_CLEANING || r.getCondition() == Room.RoomCondition.IN_SERVICE)
                        .collect(Collectors.toList())
        );
        cleaningTasksTable.setItems(list);
        cleaningTasksTable.refresh();
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Housekeeping");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    @FXML
    private void handleLogout() throws IOException {
        Main.changeScene("login-view.fxml", "HMS - Login");
    }
}
