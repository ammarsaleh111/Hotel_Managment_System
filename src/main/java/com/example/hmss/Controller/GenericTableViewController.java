package com.example.hmss.Controller;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.lang.reflect.Field;

public class GenericTableViewController<T> {

    @FXML
    private Label titleLabel;
    @FXML
    private TableView<T> tableView;

    public void setData(ObservableList<T> items, String title ) {
        titleLabel.setText(title);
        if (!tableView.getColumns().isEmpty()) {
            tableView.setItems(items);
            return;
        }
        tableView.getColumns().clear();

        if (!items.isEmpty()) {
            T firstItem = items.get(0);
            // Auto-generate columns based on the object's fields
            for (Field field : firstItem.getClass().getDeclaredFields()) {
                if (!java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                    String fieldName = field.getName();
                    TableColumn<T, Object> column = new TableColumn<>(capitalize(fieldName));
                    column.setCellValueFactory(new PropertyValueFactory<>(fieldName));
                    tableView.getColumns().add(column);
                }
            }
        }
        tableView.setItems(items);
    }
    public TableView<T> getTableView() {
        return tableView;
    }
    public void setTitle(String title) {
        if (titleLabel != null) {
            titleLabel.setText(title);
        }
    }
    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        // A more robust way to format titles like "checkInDate" -> "Check In Date"
        String[] parts = str.split("(?=[A-Z])");
        StringBuilder readableName = new StringBuilder();
        for (String part : parts) {
            readableName.append(part.substring(0, 1).toUpperCase()).append(part.substring(1)).append(" ");
        }
        return readableName.toString().trim();
    }
}
