package com.example.hmss.model;

import java.util.UUID;

public class Manager extends User {

    public Manager(String username, String password, String fullName, String email) {
        super( username, password, fullName, email,"Manager" );
    }




    public void addRoom(int roomNumber, Room.RoomType type, double price) {
        if (Database.rooms.containsKey(roomNumber)) {
            throw new IllegalArgumentException("Room with number " + roomNumber + " already exists.");
        }
        Room newRoom = new Room(roomNumber, type, price);
        Database.rooms.put(roomNumber, newRoom);
    }

    public void updateRoomPrice(int roomNumber, double newPrice) {
        Room room = Database.rooms.get(roomNumber);
        if (room == null) {
            throw new IllegalArgumentException("Room with number " + roomNumber + " not found.");
        }
        room.setPricePerNight(newPrice);
    }


    public void removeRoom(int roomNumber) {
        if (!Database.rooms.containsKey(roomNumber)) {
            throw new IllegalArgumentException("Room with number " + roomNumber + " not found.");
        }
        // Add logic here to ensure room has no future bookings before removing
        Database.rooms.remove(roomNumber);
    }
}
