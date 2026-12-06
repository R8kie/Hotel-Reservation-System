package dao;

import model.Customer;
import model.Reservation;
import model.ReservationBuilder;
import model.Room;
import model.RoomFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** U2510040 Baxtiyorova Parizod (Database, DAO layer) - all SQL for the reservation table. */
public class ReservationDao {

    // One JOIN query gives us the reservation + its room + its customer in a single result row.
    private static final String SELECT_SQL =
            "SELECT res.reservation_id, res.check_in, res.check_out, res.total_cost, res.status, "
          + "rm.room_id, rm.room_number, rm.type, rm.price, "
          + "c.customer_id, c.name, c.email, c.phone "
          + "FROM reservation res "
          + "JOIN room rm ON res.room_id = rm.room_id "
          + "JOIN customer c ON res.customer_id = c.customer_id ";

    private Connection conn() throws SQLException {
        return DatabaseManager.getInstance().getConnection();
    }

    /** INSERT, returns the generated reservation_id. */
    public int insert(Reservation r) throws SQLException {
        String sql = "INSERT INTO reservation (room_id, customer_id, check_in, check_out, total_cost, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, r.getRoom().getRoomId());
            pstmt.setInt(2, r.getCustomer().getCustomerId());
            pstmt.setString(3, r.getCheckIn().toString());    // stored as text yyyy-MM-dd
            pstmt.setString(4, r.getCheckOut().toString());
            pstmt.setDouble(5, r.getTotalCost());
            pstmt.setString(6, r.getStatus());
            pstmt.executeUpdate();
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public List<Reservation> findAll() throws SQLException {
        return query("ORDER BY res.reservation_id");
    }

    /** Booking history of one customer. */
    public List<Reservation> findByCustomer(int customerId) throws SQLException {
        return query("WHERE c.customer_id = ? ORDER BY res.check_in", customerId);
    }

    /** All ACTIVE bookings of one room - used by the service to detect date overlaps. */
    public List<Reservation> findActiveByRoom(int roomId) throws SQLException {
        return query("WHERE rm.room_id = ? AND res.status = 'ACTIVE'", roomId);
    }

    /** Returns the reservation or null. */
    public Reservation findById(int id) throws SQLException {
        List<Reservation> list = query("WHERE res.reservation_id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    /** UPDATE status (used for cancelling). */
    public int updateStatus(int id, String status) throws SQLException {
        String sql = "UPDATE reservation SET status = ? WHERE reservation_id = ?";
        try (PreparedStatement pstmt = conn().prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate();
        }
    }

    /** UPDATE dates and cost (used for modifying). */
    public int updateDates(int id, LocalDate in, LocalDate out, double totalCost) throws SQLException {
        String sql = "UPDATE reservation SET check_in = ?, check_out = ?, total_cost = ? WHERE reservation_id = ?";
        try (PreparedStatement pstmt = conn().prepareStatement(sql)) {
            pstmt.setString(1, in.toString());
            pstmt.setString(2, out.toString());
            pstmt.setDouble(3, totalCost);
            pstmt.setInt(4, id);
            return pstmt.executeUpdate();
        }
    }

    /** Shared helper: runs SELECT_SQL + a WHERE/ORDER part, so we don't repeat the loop 4 times. */
    private List<Reservation> query(String tail, Object... params) throws SQLException {
        List<Reservation> list = new ArrayList<>();
        try (PreparedStatement pstmt = conn().prepareStatement(SELECT_SQL + tail)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** Converts one database row into a Reservation object (uses Factory + Builder). */
    private Reservation mapRow(ResultSet rs) throws SQLException {
        Room room = RoomFactory.create(rs.getString("type"), rs.getInt("room_id"),
                rs.getString("room_number"), rs.getDouble("price"));
        Customer customer = new Customer(rs.getInt("customer_id"), rs.getString("name"),
                rs.getString("email"), rs.getString("phone"));
        return new ReservationBuilder()
                .id(rs.getInt("reservation_id"))
                .room(room)
                .customer(customer)
                .dates(LocalDate.parse(rs.getString("check_in")), LocalDate.parse(rs.getString("check_out")))
                .totalCost(rs.getDouble("total_cost"))
                .status(rs.getString("status"))
                .build();
    }
}
