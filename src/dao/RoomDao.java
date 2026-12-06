package dao;

import model.Room;
import model.RoomFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**U2510040 Baxtiyorova Parizod(Database, DAO layer) - all SQL for the room table. */
public class RoomDao {

    /** SELECT all rooms (same pattern as case 1 of BMI_U2510147). */
    public List<Room> findAll() throws SQLException {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT room_id, room_number, type, price FROM room ORDER BY room_number";
        Connection conn = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rset = pstmt.executeQuery()) {
            while (rset.next()) {
                // Factory decides which subclass (StandardRoom/DeluxeRoom/Suite) to create
                rooms.add(RoomFactory.create(rset.getString("type"), rset.getInt("room_id"),
                        rset.getString("room_number"), rset.getDouble("price")));
            }
        }
        return rooms;
    }

    /** Returns the room or null if the ID does not exist. */
    public Room findById(int roomId) throws SQLException {
        String sql = "SELECT room_id, room_number, type, price FROM room WHERE room_id = ?";
        Connection conn = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, roomId);
            try (ResultSet rset = pstmt.executeQuery()) {
                if (rset.next()) {
                    return RoomFactory.create(rset.getString("type"), rset.getInt("room_id"),
                            rset.getString("room_number"), rset.getDouble("price"));
                }
            }
        }
        return null;
    }
}
