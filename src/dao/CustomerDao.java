package dao;

import model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** U2510040 Baxtiyorova Parizod (Database, DAO layer) - INSERT / SELECT / UPDATE / DELETE for customers. */
public class CustomerDao {

    private Connection conn() throws SQLException {
        return DatabaseManager.getInstance().getConnection();
    }

    /** INSERT, returns the new auto-generated customer_id. */
    public int insert(Customer c) throws SQLException {
        String sql = "INSERT INTO customer (name, email, phone) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, c.getName());
            pstmt.setString(2, c.getEmail());
            pstmt.setString(3, c.getPhone());
            pstmt.executeUpdate();
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public List<Customer> findAll() throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT customer_id, name, email, phone FROM customer ORDER BY customer_id";
        try (PreparedStatement pstmt = conn().prepareStatement(sql);
             ResultSet rset = pstmt.executeQuery()) {
            while (rset.next()) {
                list.add(new Customer(rset.getInt("customer_id"), rset.getString("name"),
                        rset.getString("email"), rset.getString("phone")));
            }
        }
        return list;
    }

    /** Returns the customer or null if not found. */
    public Customer findById(int id) throws SQLException {
        String sql = "SELECT customer_id, name, email, phone FROM customer WHERE customer_id = ?";
        try (PreparedStatement pstmt = conn().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rset = pstmt.executeQuery()) {
                if (rset.next()) {
                    return new Customer(rset.getInt("customer_id"), rset.getString("name"),
                            rset.getString("email"), rset.getString("phone"));
                }
            }
        }
        return null;
    }

    /** UPDATE, returns number of rows changed (0 = not found). */
    public int update(Customer c) throws SQLException {
        String sql = "UPDATE customer SET name = ?, email = ?, phone = ? WHERE customer_id = ?";
        try (PreparedStatement pstmt = conn().prepareStatement(sql)) {
            pstmt.setString(1, c.getName());
            pstmt.setString(2, c.getEmail());
            pstmt.setString(3, c.getPhone());
            pstmt.setInt(4, c.getCustomerId());
            return pstmt.executeUpdate();
        }
    }

    /**
     * DELETE, but only if the customer has no ACTIVE reservations.
     * Returns number of rows deleted (0 = not found OR still has active bookings).
     */
    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM customer WHERE customer_id = ? AND NOT EXISTS "
                + "(SELECT 1 FROM reservation WHERE customer_id = ? AND status = 'ACTIVE')";
        try (PreparedStatement pstmt = conn().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate();
        }
    }
}
