package com.example.hmss.model;

public class Housekeeper extends User {

    public Housekeeper(String username, String password, String fullName, String email) {
        super(username, password, fullName, email,"Housekeeper");
    }



    public void markRoomAsClean(Room room) {
        if (room.getCondition() == Room.RoomCondition.NEEDS_CLEANING || room.getCondition() == Room.RoomCondition.IN_SERVICE) {
            room.setCondition(Room.RoomCondition.CLEAN);
            System.out.println("Room " + room.getRoomNumber() + " has been marked as CLEAN.");
        } else {
            throw new IllegalStateException("This room does not need cleaning or is already clean.");
        }
    }


    public void startCleaningRoom(Room room) {
        if (room.getCondition() == Room.RoomCondition.NEEDS_CLEANING) {
            room.setCondition(Room.RoomCondition.IN_SERVICE);
            System.out.println("Housekeeper started cleaning Room " + room.getRoomNumber());
        }
    }
}
