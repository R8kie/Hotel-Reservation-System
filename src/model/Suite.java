package model;

/*
Irina
Top-level room (inheritance from Room). 
*/

public class Suite extends Room
{
    public Suite(int roomId, String roomNumber, double pricePerNight) 
   {
        super(roomId, roomNumber, pricePerNight);
    }

    @Override
    public String getType() { return "SUITE"; }

    @Override
    public String getAmenities() { return "Bedroom + living room, jacuzzi, minibar, breakfast"; }
}
