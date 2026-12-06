package model;

/* 
 Irina (Model classes, design patterns)
 Abstract parent of all room types
 private fields + getters/setters
 Subclasses override the abstract methods (polymorphism)
 */

  public abstract class Room 
   {
    private int roomId;
    private String roomNumber;
    private double pricePerNight;

    public Room(int roomId, String roomNumber, double pricePerNight) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.pricePerNight = pricePerNight;
    }

    public int getRoomId() { return roomId; }
    public String getRoomNumber() { return roomNumber; }
    public double getPricePerNight() { return pricePerNight; }

    public void setRoomId(int roomId) { this.roomId = roomId; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }

  //each subclass returns its own type name: standart/deluxe/suite 
    public abstract String getType();

  //each subclass describes what is included in the room
    public abstract String getAmenities();

    @Override
    public String toString() //method that returns a readable text description of a hotel room obj
     {
        return String.format("Room %s | %s | $%.2f/night | %s",
                roomNumber, getType(), pricePerNight, getAmenities());
    }
}
