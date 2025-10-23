package com.example.hmss.Controller;

import com.example.hmss.model.Database;
import com.example.hmss.model.Manager;
import com.example.hmss.model.Room;
import javafx.collections.FXCollections;
import javafx.collections.MapChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class AdminDashboardMainController implements Initializable {

    @FXML
    private Label totalRoomsLabel, occupiedRoomsLabel, availableRoomsLabel;
    @FXML
    private TableView<Room> roomsTable;

    private AdminDashboardController parentController;

    public void setAdminDashboardController(AdminDashboardController parentController ) {
        this.parentController = parentController;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupTableColumns();

        // Listen to changes on the rooms map so the dashboard updates when rooms are added/removed/changed
        Database.rooms.addListener((MapChangeListener<Integer, Room>) change -> loadDashboardData());

        // Also, refresh data when this view becomes visible.
        roomsTable.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                loadDashboardData();
            }
        });

        loadDashboardData();
    }

    private void setupTableColumns() {
        TableColumn<Room, Integer> roomNumCol = new TableColumn<>("Room No.");
        roomNumCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        TableColumn<Room, Room.RoomType> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        TableColumn<Room, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("pricePerNight"));
        TableColumn<Room, Room.RoomStatus> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Action column with Remove button
        TableColumn<Room, Void> actionCol = new TableColumn<>("Action");
        actionCol.setCellFactory(getRemoveButtonCellFactory());

        roomsTable.getColumns().addAll(roomNumCol, typeCol, priceCol, statusCol, actionCol);
    }

    public void loadDashboardData() {
        ObservableList<Room> rooms = FXCollections.observableArrayList(Database.rooms.values());
        long occupiedCount = Database.rooms.values().stream().filter(r -> r.getStatus() == Room.RoomStatus.OCCUPIED).count();
        long totalCount = Database.rooms.size();
        totalRoomsLabel.setText(String.valueOf(totalCount));
        occupiedRoomsLabel.setText(String.valueOf(occupiedCount));
        availableRoomsLabel.setText(String.valueOf(totalCount - occupiedCount));
        // Ensure table shows the latest rooms list
        roomsTable.setItems(rooms);
        roomsTable.refresh();
    }

    @FXML
    private void handleAddRoom() {
        if (parentController != null) {
            parentController.openAddRoomDialog();
        }
    }
    // --- ADD THESE TWO NEW METHODS ---
    private Callback<TableColumn<Room, Void>, TableCell<Room, Void>> getRemoveButtonCellFactory() {
        return new Callback<TableColumn<Room, Void>, TableCell<Room, Void>>() {
            @Override
            public TableCell<Room, Void> call(final TableColumn<Room, Void> param) {
                return new TableCell<Room, Void>() {
                    private final Button btn = new Button("Remove");
                    {
                        btn.setStyle("-fx-background-color: #FF8A80; -fx-text-fill: black;");
                        btn.setOnAction(event -> {
                            Room room = getTableView().getItems().get(getIndex());
                            handleRemoveRoom(room);
                        });
                    }

                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(btn);
                        }
                    }
                };
            }
        };
    }

    private void handleRemoveRoom(Room room) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Deletion");
        confirmation.setHeaderText("Are you sure you want to remove Room " + room.getRoomNumber() + "?");
        confirmation.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                Manager manager = (Manager) Database.users.get("admin");
                manager.removeRoom(room.getRoomNumber());
                // The listener will auto-refresh the table, but we can force it just in case
                loadDashboardData();
            } catch (IllegalStateException e) {
                new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
            }
        }
    }
}
