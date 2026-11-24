package org.example.model;
import java.util.HashSet;
import java.util.Set;

public class Event {
    private final int id;
    private final String name;
    private int availableSeats;
    private final int totalSeats;
    private final Set<Integer> occupiedSeats = new HashSet<>();

    public Event(int id, String name, int availableSeats) {
        this.id = id;
        this.name = name;
        this.availableSeats = availableSeats;
        this.totalSeats = availableSeats;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void increaseAvailableSeats() {
        availableSeats++;
    }

    public void decreaseAvailableSeats() {
        if (availableSeats <= 0) {
            throw new IllegalStateException("No available seats");
        }
        availableSeats--;
    }
    public void occupySeat(int seatNumber) {
        if (seatNumber < 1 || seatNumber > totalSeats) {
            throw new IllegalArgumentException("Invalid seat number");
        }

        if (!occupiedSeats.add(seatNumber)) {
            throw new IllegalStateException("Seat already occupied");
        }
    }

    public void releaseSeat(int seatNumber) {
        occupiedSeats.remove(seatNumber);
    }

//    public void BadMethod() {
//    }
}
