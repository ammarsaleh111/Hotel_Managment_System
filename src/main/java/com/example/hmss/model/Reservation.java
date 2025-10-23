package com.example.hmss.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.io.Serializable;

public class Reservation implements Serializable {
    private final String reservationId;
    private final Guest guest;
    private final Room room;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final double totalCost;
    private boolean isCheckedIn;
    private final LocalDateTime createdAt; // For the 24-hour cancellation rule

    public Reservation(Guest guest, Room room, LocalDate checkInDate, LocalDate checkOutDate) {
        if (checkInDate == null || checkOutDate == null) {
            throw new IllegalArgumentException("Check-in and Check-out dates cannot be null.");
        }
        if (checkInDate.isAfter(checkOutDate) || checkInDate.isEqual(checkOutDate)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }
        this.reservationId = UUID.randomUUID().toString().substring(0, 8).toUpperCase(); // A shorter, readable ID
        this.guest = guest;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalCost = calculateTotalCost();
        this.isCheckedIn = false;
        this.createdAt = LocalDateTime.now(); // Records the exact moment of creation
    }

    /**
     * Calculates the total cost of the stay based on the number of nights.
     * @return The total cost as a double.
     */
    private double calculateTotalCost() {
        long numberOfNights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        if (numberOfNights <= 0) {
            numberOfNights = 1; // Minimum stay is 1 night
        }
        return room.getPricePerNight() * numberOfNights;
    }

    // --- GETTERS ---
    // These are essential for JavaFX PropertyValueFactory to work in tables.

    public String getReservationId() {
        return reservationId;
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public boolean isCheckedIn() {
        return isCheckedIn;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // --- SETTER ---
    // This is used by the Receptionist to change the state.

    public void setCheckedIn(boolean checkedIn) {
        isCheckedIn = checkedIn;
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "id='" + reservationId + '\'' +
                ", guest=" + guest.getFullName() +
                ", room=" + room.getRoomNumber() +
                ", checkIn=" + checkInDate +
                ", isCheckedIn=" + isCheckedIn +
                '}';
    }
}
