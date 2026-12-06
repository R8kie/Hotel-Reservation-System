package service;

import model.Reservation;

/** Shahina
Observer: prints a short message whenever a reservation changes */
public class ConsoleNotifier implements ReservationListener {
    @Override
    public void onReservationCreated(Reservation r) {
        System.out.println("[Notification] Booking #" + r.getReservationId() + " created for " + r.getCustomer().getName());
    }

    @Override
    public void onReservationModified(Reservation r) {
        System.out.println("[Notification] Booking #" + r.getReservationId() + " modified.");
    }

    @Override
    public void onReservationCancelled(Reservation r) {
        System.out.println("[Notification] Booking #" + r.getReservationId() + " cancelled.");
    }
}
