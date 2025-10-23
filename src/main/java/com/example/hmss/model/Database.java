package com.example.hmss.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Database {

    // Using Maps is the correct, high-performance way to build a database.
    // It allows instant lookups, e.g., Database.users.get("username").
    // A List would require looping through every single user to find one.
    public static final ObservableMap<Integer, Room> rooms = FXCollections.observableHashMap();
    public static final ObservableMap<String, Reservation> reservations = FXCollections.observableHashMap();
    public static final ObservableMap<String, User> users = FXCollections.observableHashMap();

//    static {
//        // Initialize with some data
//        rooms.put(101, new Room(101, Room.RoomType.SINGLE, 1600.0));
//        rooms.put(102, new Room(102, Room.RoomType.SINGLE, 110.0));
//        rooms.put(201, new Room(201, Room.RoomType.DOUBLE, 180.0));
//        rooms.put(301, new Room(301, Room.RoomType.SUITE, 350.0));
//
//        Guest guest1 = new Guest("guest", "pass", "John Doe", "john.doe@email.com");
//        guest1.getWallet().deposit(1500);
//        users.put(guest1.getUsername(), guest1);
//
//        Guest guest2 = new Guest("guest2", "pass","Jane Deer", "jane.deer@email.com");
//        guest2.getWallet().deposit(1500);
//        users.put(guest2.getUsername(), guest2);
//
//        Receptionist rec1 = new Receptionist("rec", "pass", "Jane Smith", "jane.smith@email.com");
//        users.put(rec1.getUsername(), rec1);
//
//        Manager manager1 = new Manager("admin", "admin", "Admin Boss", "admin@hotel.com");
//        users.put(manager1.getUsername(), manager1);
//
//        // Add a housekeeper account so housekeeping dashboard can be used
//        Housekeeper hk1 = new Housekeeper("hk", "pass", "Sam Cleaner", "hk@hotel.com");
//        users.put(hk1.getUsername(), hk1);
//    }

    public static User login(String username, String password) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public static List<Room> findAvailableRooms(LocalDate checkIn, LocalDate checkOut, Room.RoomType type) {
        List<Room> availableRooms = new ArrayList<>();
        for (Room room : rooms.values()) {
            if (type != null && room.getType() != type) {
                continue;
            }
            boolean isBooked = reservations.values().stream()
                    .anyMatch(res -> res.getRoom().getRoomNumber() == room.getRoomNumber() &&
                            checkIn.isBefore(res.getCheckOutDate()) &&
                            checkOut.isAfter(res.getCheckInDate()));
            if (!isBooked && room.getStatus() == Room.RoomStatus.AVAILABLE) {
                availableRooms.add(room);
            }
        }
        return availableRooms;
    }

    // --- CORRECTED METHODS ---

    /**
     * Returns a list of all reservations in the system.
     * This is the corrected version without the generic type error.
     * @return An ObservableList of Reservation objects.
     */
    public static ObservableList<Reservation> getAllReservations() {
        // The cast is no longer needed because the method signature is correct.
        return FXCollections.observableArrayList(reservations.values());
    }

    /**
     * Returns a list of all users in the system.
     * @return An ObservableList of User objects.
     */
    public static ObservableList<User> getAllUsers() {
        return FXCollections.observableArrayList(users.values());
    }
}
