package exception;
/** Shahina
(Services, exceptions, tests) - thrown when a room is booked for the chosen dates. */
public class RoomNotAvailableException extends Exception {
    public RoomNotAvailableException(String message) { 
      super(message); 
    }
}
