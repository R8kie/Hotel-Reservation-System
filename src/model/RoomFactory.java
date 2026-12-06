package model;

/*
Irina
FACTORY pattern: DAO reads a type string ("DELUXE") from the database and asks the factory for the right Room subclass
*/

public class RoomFactory 
{
//utility class: holds only static helper methods, no need to create obj just call methods on the class name
    private RoomFactory() { }   
  
    public static Room create(String type, int id, String number, double price) 
  {
        switch (type.toUpperCase()) 
        {
            case "STANDARD": return new StandardRoom(id, number, price);
            case "DELUXE":   return new DeluxeRoom(id, number, price);
            case "SUITE":    return new Suite(id, number, price);
            default: throw new IllegalArgumentException("Unknown room type: " + type);
        }
    }
}
