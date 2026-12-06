package model;

/*
Irina
Mid-level room (inheritance from Room)
*/

public class DeluxeRoom extends Room 
{
    public DeluxeRoom(int roomId, String roomNumber, double pricePerNight)  
   {
        super(roomId, roomNumber, pricePerNight);
    }

    @Override
    public String getType() { return "DELUXE"; }

    @Override
    public String getAmenities() { return "King bed, balcony, minibar, Wi-Fi, TV"; }
}
