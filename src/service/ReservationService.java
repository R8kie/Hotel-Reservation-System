package service;

import dao.ReservationDao;
import dao.RoomDao;
import exception.CustomerNotFoundException;
import exception.InvalidDateRangeException;
import exception.RoomNotAvailableException;
import model.Customer;
import model.Reservation;
import model.ReservationBuilder;
import model.Room;
import util.DateUtil;
import util.Validator;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

 //Shahina
 //availability check, price calculation, create / modify / cancel
 //Also the "subject" of the Observer pattern: it tells all listeners about changes

public class ReservationService {
    private final RoomDao roomDao = new RoomDao();
    private final ReservationDao reservationDao = new ReservationDao();
    private final CustomerService customerService;
    private final PriceCalculator calculator = new PriceCalculator(new LongStayPricing());
    private final List<ReservationListener> listeners = new ArrayList<>();

    public ReservationService(CustomerService customerService) {
        this.customerService = customerService;
    }

    //Observer pattern: register someone who wants to be told about changes
    public void addListener(ReservationListener listener) {
        listeners.add(listener);
    }

    /**
     * Rooms free for the whole date range, optionally filtered by type and max price
     * @param type     "STANDARD"/"DELUXE"/"SUITE", or empty for any type
     * @param maxPrice maximum price per night, or 0 for no limit
     */
    public List<Room> searchAvailableRooms(LocalDate in, LocalDate out, String type, double maxPrice)
            throws SQLException, InvalidDateRangeException {
        Validator.validateDateRange(in, out);
        Validator.validateMaxPrice(maxPrice);
        List<Room> result = new ArrayList<>();
        for (Room room : roomDao.findAll()) {
            result.add(room);
        }
        // streams: keep only rooms that match the filters AND are free on those dates
        List<Room> filtered = result.stream()
                .filter(r -> type == null || type.isEmpty() || r.getType().equalsIgnoreCase(type))
                .filter(r -> maxPrice == 0 || r.getPricePerNight() <= maxPrice)
                .collect(Collectors.toList());
        List<Room> available = new ArrayList<>();
        for (Room r : filtered) {
            if (isRoomFree(r.getRoomId(), in, out, -1)) {
                available.add(r);
            }
        }
        return available;
    }

    //True if no ACTIVE booking of this room overlaps the dates (ignoring one reservation ID when modifying)
    private boolean isRoomFree(int roomId, LocalDate in, LocalDate out, int ignoreReservationId) throws SQLException {
        return reservationDao.findActiveByRoom(roomId).stream()
                .filter(r -> r.getReservationId() != ignoreReservationId)
                .noneMatch(r -> DateUtil.overlaps(in, out, r.getCheckIn(), r.getCheckOut()));
    }

    public Reservation createReservation(int roomId, int customerId, LocalDate in, LocalDate out)
            throws SQLException, InvalidDateRangeException, RoomNotAvailableException, CustomerNotFoundException {
        Validator.validateDateRange(in, out);
        if (in.isBefore(LocalDate.now())) {
            throw new InvalidDateRangeException("Check-in date cannot be in the past.");
        }
        Room room = roomDao.findById(roomId);
        if (room == null) {
            throw new RoomNotAvailableException("Room with ID " + roomId + " does not exist.");
        }
        Customer customer = customerService.getCustomer(customerId);   // throws if missing

        if (!isRoomFree(roomId, in, out, -1)) {
            throw new RoomNotAvailableException("Room " + room.getRoomNumber() + " is already booked for these dates.");
        }

        long nights = ChronoUnit.DAYS.between(in, out);
        double total = calculator.calculateTotal(room.getPricePerNight(), nights);

        // Builder pattern in action
        Reservation reservation = new ReservationBuilder()
                .room(room).customer(customer).dates(in, out)
                .totalCost(total).status(Reservation.ACTIVE).build();
        reservation.setReservationId(reservationDao.insert(reservation));

        listeners.forEach(l -> l.onReservationCreated(reservation));
        return reservation;
    }

    public Reservation modifyReservation(int reservationId, LocalDate newIn, LocalDate newOut)
            throws SQLException, InvalidDateRangeException, RoomNotAvailableException {
        Validator.validateDateRange(newIn, newOut);
        if (newIn.isBefore(LocalDate.now())) {
            throw new InvalidDateRangeException("Check-in date cannot be in the past.");
        }
        Reservation r = findActiveReservation(reservationId);

        // ignore this reservation's own old dates when checking for clashes
        if (!isRoomFree(r.getRoom().getRoomId(), newIn, newOut, reservationId)) {
            throw new RoomNotAvailableException("Room " + r.getRoom().getRoomNumber() + " is not free for the new dates.");
        }
        long nights = ChronoUnit.DAYS.between(newIn, newOut);
        double total = calculator.calculateTotal(r.getRoom().getPricePerNight(), nights);

        reservationDao.updateDates(reservationId, newIn, newOut, total);
        r.setCheckIn(newIn);
        r.setCheckOut(newOut);
        r.setTotalCost(total);

        listeners.forEach(l -> l.onReservationModified(r));
        return r;
    }

    public void cancelReservation(int reservationId) throws SQLException {
        Reservation r = findActiveReservation(reservationId);
        reservationDao.updateStatus(reservationId, Reservation.CANCELLED);
        r.setStatus(Reservation.CANCELLED);
        listeners.forEach(l -> l.onReservationCancelled(r));
    }

    public List<Reservation> getAllReservations() throws SQLException {
        return reservationDao.findAll();
    }

    public List<Reservation> getCustomerHistory(int customerId) throws SQLException {
        return reservationDao.findByCustomer(customerId);
    }

    public Reservation getReservation(int id) throws SQLException {
        Reservation r = reservationDao.findById(id);
        if (r == null) {
            throw new IllegalArgumentException("No reservation found with ID " + id + ".");
        }
        return r;
    }

    //Helper: returns the reservation only if it exists and is still ACTIVE
    private Reservation findActiveReservation(int id) throws SQLException {
        Reservation r = getReservation(id);
        if (!r.isActive()) {
            throw new IllegalArgumentException("Reservation #" + id + " is already cancelled.");
        }
        return r;
    }
}
