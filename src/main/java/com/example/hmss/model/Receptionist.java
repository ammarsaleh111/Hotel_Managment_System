package com.example.hmss.model;

public class Receptionist extends User {

    public Receptionist(String username, String password, String fullName, String email) {
        super( username, password, fullName, email,"Receptionist");
    }



    public void checkIn(Reservation reservation) {
        if (reservation.getRoom().getStatus() == Room.RoomStatus.OCCUPIED) {
            throw new IllegalStateException("Cannot check in. Room " + reservation.getRoom().getRoomNumber() + " is already occupied.");
        }
        reservation.setCheckedIn(true);
        reservation.getRoom().setStatus(Room.RoomStatus.OCCUPIED);
        // Ensure observers are notified of room state change
        Database.rooms.put(reservation.getRoom().getRoomNumber(), reservation.getRoom());
    }


    public void checkOut(Reservation reservation) {
        if (!reservation.isCheckedIn()) {
            throw new IllegalStateException("Cannot check out a guest who has not checked in.");
        }
        Room room = reservation.getRoom();
        // After checkout the room should not be available for booking until cleaned.
        room.setStatus(Room.RoomStatus.MAINTENANCE);
        // Mark that housekeeping needs to service the room.
        room.setCondition(Room.RoomCondition.NEEDS_CLEANING);

        // Put the room back into the map to notify listeners of the change
        Database.rooms.put(room.getRoomNumber(), room);

        // The reservation itself is complete, we can remove it from active reservations
        // Or move it to an archive, but for now, we'll remove it.
        Database.reservations.remove(reservation.getReservationId());
    }
}
