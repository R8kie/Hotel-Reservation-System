package model;

import java.time.LocalDate;//lib represents a date with no time and no time zone, such as 2026-12-06

/*
Irina
BUILDER pattern -> Reservation step by step instead of one long constructor call:
new ReservationBuilder().room(r).customer(c).dates(in, out).totalCost(100).build();
*/

public class ReservationBuilder 
{
    private int id = 0;
    private Room room;
    private Customer customer;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private double totalCost;
    private String status = Reservation.ACTIVE;
  //id
  public ReservationBuilder id(int id) 
    { 
      this.id = id; 
      return this; 
    }
 //room 
 public ReservationBuilder room(Room room) 
    {
      this.room = room; 
      return this; 
    }
 //customer
  public ReservationBuilder customer(Customer customer) 
    {
      this.customer = customer; 
      return this; 
    }
//dates
  public ReservationBuilder dates(LocalDate in, LocalDate out) 
    {
      this.checkIn = in; 
      this.checkOut = out; 
      return this; 
    }
//cost
  public ReservationBuilder totalCost(double totalCost) 
    {
      this.totalCost = totalCost; 
      return this; 
    }
//status
  public ReservationBuilder status(String status) 
    {
      this.status = status;
      return this; 
    }

// checks that all required parts were set, then creates the Reservation
    public Reservation build() 
  {
        if (room == null || customer == null || checkIn == null || checkOut == null) 
        {
            throw new IllegalStateException("Room, customer and dates are required.");
        }
        return new Reservation(id, room, customer, checkIn, checkOut, totalCost, status);
    }
}
