package com.example.hmss.model;
import java.io.Serializable;

public class Room implements Serializable{
    private int roomNumber;
    private RoomType type;
    private double pricePerNight;
    private RoomStatus status;
    private RoomCondition condition; // --- ADD THIS FIELD ---

    public enum RoomCondition {
        CLEAN,              // Ready for a guest
        NEEDS_CLEANING,     // Guest has checked out, needs service
        IN_SERVICE          // Currently being cleaned
    }
    public enum RoomType { SINGLE, DOUBLE, SUITE }
    public enum RoomStatus { AVAILABLE, OCCUPIED, MAINTENANCE }

    public Room(int roomNumber, RoomType type, double pricePerNight) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.status = RoomStatus.AVAILABLE;
        this.condition = RoomCondition.CLEAN; // default
    }

    public int getRoomNumber() { return roomNumber; }
    public RoomType getType() { return type; }
    public double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }
    public RoomStatus getStatus() { return status; }
    public void setStatus(RoomStatus status) { this.status = status; }
    public RoomCondition getCondition() { return condition; }
    public void setCondition(RoomCondition condition) { this.condition = condition; }
    @Override
    public String toString() {
        return "Room{number=" + roomNumber + ", type=" + type + ", price=" + pricePerNight + ", status=" + status + "}";
    }
}
