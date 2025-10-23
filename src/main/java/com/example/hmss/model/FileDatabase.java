// language: java
package com.example.hmss.model;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class FileDatabase {

    private static final String ROOMS_FILE = "rooms.dat";
    private static final String USERS_FILE = "users.dat";
    private static final String RESERVATIONS_FILE = "reservations.dat";

    // --- DATA LOADING METHOD ---
    @SuppressWarnings("unchecked")
    public static void loadData() {
        // Load plain HashMaps (written by saveAllData) and put into JavaFX ObservableMaps
        Map<Integer, Room> loadedRooms = (Map<Integer, Room>) loadObjectFromFile(ROOMS_FILE);
        if (loadedRooms != null) {
            Database.rooms.clear();
            Database.rooms.putAll(loadedRooms);
        }

        Map<String, User> loadedUsers = (Map<String, User>) loadObjectFromFile(USERS_FILE);
        if (loadedUsers != null && !loadedUsers.isEmpty()) {
            Database.users.clear();
            Database.users.putAll(loadedUsers);
        } else {
            createDefaultUsers(); // If file doesn't exist or is empty, create defaults
        }

        Map<String, Reservation> loadedReservations = (Map<String, Reservation>) loadObjectFromFile(RESERVATIONS_FILE);
        if (loadedReservations != null) {
            Database.reservations.clear();
            Database.reservations.putAll(loadedReservations);
        }
    }

    // --- DATA SAVING METHOD ---
    public static void saveAllData() {
        // Copy ObservableMaps into plain HashMaps to avoid serializing JavaFX internals
        saveObjectToFile(new HashMap<>(Database.rooms), ROOMS_FILE);
        saveObjectToFile(new HashMap<>(Database.users), USERS_FILE);
        saveObjectToFile(new HashMap<>(Database.reservations), RESERVATIONS_FILE);
    }

    // --- GENERIC HELPER METHODS ---
    private static void saveObjectToFile(Object object, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(object);
        } catch (IOException e) {
            System.err.println("Error saving to file " + filename + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Object loadObjectFromFile(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println(filename + " not found. Starting fresh.");
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading from file " + filename + ": " + e.getMessage());
            return null; // Return null on error so the app can start fresh
        }
    }

    // Helper to create initial data if files don't exist
    private static void createDefaultUsers() {
        if (!Database.users.isEmpty()) return;
        Manager manager = new Manager("admin", "admin", "Admin Boss", "admin@hotel.com");
        Receptionist rec = new Receptionist("rec", "pass", "Jane Smith", "jane.smith@email.com");
        Housekeeper hk = new Housekeeper("hk", "pass", "Maria Garcia", "maria.g@hotel.com");
        Database.users.put(manager.getUsername(), manager);
        Database.users.put(rec.getUsername(), rec);
        Database.users.put(hk.getUsername(), hk);
        saveObjectToFile(new HashMap<>(Database.users), USERS_FILE);
    }
}
