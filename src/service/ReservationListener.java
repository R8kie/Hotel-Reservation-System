//Shahina
package service;
import model.Reservation;

//OBSERVER pattern (interface)
//any class that implements this gets notified when a reservation changes
public interface ReservationListener {
    void onReservationCreated(Reservation reservation);
    void onReservationModified(Reservation reservation);
    void onReservationCancelled(Reservation reservation);
}
