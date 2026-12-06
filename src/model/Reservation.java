package model;

import java.time.LocalDate; //lib represents only date
import java.time.temporal.ChronoUnit; //between(a, b) method counts how many of that unit lie between two dates

/*
Irina
Reservation entity: created through ReservationBuilder (builder pattern)
*/

public class Reservation 
{
    public static final String ACTIVE = "ACTIVE";
    public static final String CANCELLED = "CANCELLED";

    private int reservationId;
    private Room room;
    private Customer customer;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private double totalCost;
    private String status;

    // Package-private: only the builder (same package) can create a Reservation.
    Reservation(int reservationId, Room room, Customer customer,
                LocalDate checkIn, LocalDate checkOut, double totalCost, String status) {
        this.reservationId = reservationId;
        this.room = room;
        this.customer = customer;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalCost = totalCost;
        this.status = status;
    }

    public int getReservationId() { return reservationId; }
    public Room getRoom() { return room; }
    public Customer getCustomer() { return customer; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public double getTotalCost() { return totalCost; }
    public String getStatus() { return status; }

    public void setReservationId(int reservationId) { this.reservationId = reservationId; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }
    public void setStatus(String status) { this.status = status; }

    public boolean isActive() { return ACTIVE.equals(status); }

    // number of nights between check-in and check-out
    public long getNights() { return ChronoUnit.DAYS.between(checkIn, checkOut); }

    @Override
    public String toString() //builds one line summarizing the whole reservation
    {
        return String.format("Reservation #%d | Room %s (%s) | Customer: %s | %s -> %s (%d nights) | Total: $%.2f | %s",
                reservationId, room.getRoomNumber(), room.getType(), customer.getName(),
                checkIn, checkOut, getNights(), totalCost, status);
    }
}
