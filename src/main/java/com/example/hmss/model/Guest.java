package com.example.hmss.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;


public class Guest extends User {
    private final Wallet wallet;
    private final List<Reservation> bookingHistory;

    public Guest(String username, String password, String fullName, String email) {
        this(username, password, fullName, email, 0.0);
    }

    // New constructor to allow initial balance during registration
    public Guest(String username, String password, String fullName, String email, double initialBalance) {
        super( username, password, fullName, email,"Guest");
        this.wallet = new Wallet(initialBalance);
        this.bookingHistory = new ArrayList<>();
    }



    public Reservation bookReservation(Room room, LocalDate checkInDate, LocalDate checkOutDate) {
        // Check for overlapping reservations for the same room to prevent double-booking
        boolean isAlreadyBooked = Database.reservations.values().stream()
                .anyMatch(res -> res.getRoom().getRoomNumber() == room.getRoomNumber()
                        && checkInDate.isBefore(res.getCheckOutDate())
                        && checkOutDate.isAfter(res.getCheckInDate()));

        if (isAlreadyBooked) {
            throw new IllegalStateException("This room is already booked for the chosen period.");
        }

        Reservation reservation = new Reservation(this, room, checkInDate, checkOutDate);
        double totalCost = reservation.getTotalCost();

        if (this.wallet.getBalance() < totalCost) {
            throw new IllegalStateException("Insufficient funds. Wallet balance: " + wallet.getBalance() + ", Cost: " + totalCost);
        }

        this.wallet.withdraw(totalCost);
        this.bookingHistory.add(reservation);
        Database.reservations.put(reservation.getReservationId(), reservation);

        return reservation;
    }


    // java
    public void cancelReservation(Reservation reservation) {
        if (!this.bookingHistory.contains(reservation)) {
            throw new IllegalArgumentException("This reservation does not belong to the current guest.");
        }

        long hoursSinceBooking = ChronoUnit.HOURS.between(reservation.getCreatedAt(), LocalDateTime.now());
        if (hoursSinceBooking > 24) {
            throw new IllegalStateException("Cancellation failed. Reservations can only be cancelled within 24 hours of booking.");
        }

        // Refund
        System.out.println("Cancellation approved. Refunding the cost...");
        this.wallet.deposit(reservation.getTotalCost());
        this.bookingHistory.remove(reservation);
        if (reservation.isCheckedIn()) {
            reservation.getRoom().setStatus(Room.RoomStatus.AVAILABLE);
        }
        // Free the room so it appears available in admin dashboard
        Room room = reservation.getRoom();
        if (room != null) {
            try {
                // Set room status to AVAILABLE (adjust enum name if different in your Room class)
                room.setStatus(Room.RoomStatus.AVAILABLE);
            } catch (Exception ignored) { /* adjust if your API differs */ }

            // Ensure ObservableMap notifications: replace entry in Database.rooms
            Database.rooms.put(room.getRoomNumber(), room);
        }

        // Remove reservation from global map so admin UI and availability reflect the change
        Database.reservations.remove(reservation.getReservationId());

        // Persist changes to disk
        FileDatabase.saveAllData();
    }

    public Wallet getWallet() { return wallet; }
    public List<Reservation> getBookingHistory() { return bookingHistory; }
}
