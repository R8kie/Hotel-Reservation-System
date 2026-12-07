package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Baxtiyorova Parizod (Database, DAO layer) - SINGLETON pattern.
 * Only one DatabaseManager exists in the whole program, so every DAO shares one connection.
 * Uses SQLite: the file hotel.db is created automatically on first run.
 * (In BMI_U2510040 we opened the connection in main; here it is moved to its own class.)
 */
public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:hotel.db";
    private static DatabaseManager instance;   // the one and only instance
    private Connection connection;

    private DatabaseManager() { }               // private constructor = nobody else can call "new"

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /** Opens the connection the first time (or again if it was closed). */
    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL);
        }
        return connection;
    }

    /** Creates missing tables and brings the room inventory up to its configured size. */
    public synchronized void initialize() throws SQLException {
        Connection conn = getConnection();
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS room ("
                    + "room_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "room_number TEXT UNIQUE NOT NULL, "
                    + "type TEXT NOT NULL, "
                    + "price REAL NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS customer ("
                    + "customer_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "name TEXT NOT NULL, "
                    + "email TEXT NOT NULL, "
                    + "phone TEXT NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS reservation ("
                    + "reservation_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "room_id INTEGER NOT NULL, "
                    + "customer_id INTEGER NOT NULL, "
                    + "check_in TEXT NOT NULL, "
                    + "check_out TEXT NOT NULL, "
                    + "total_cost REAL NOT NULL, "
                    + "status TEXT NOT NULL, "
                    + "FOREIGN KEY (room_id) REFERENCES room(room_id), "
                    + "FOREIGN KEY (customer_id) REFERENCES customer(customer_id))");
        }
        seedRooms(conn);
    }

    private static final int ROOMS_PER_TYPE = 10;
    private static final RoomInventory[] ROOM_INVENTORY = {
            new RoomInventory("STANDARD", 1, 65),
            new RoomInventory("DELUXE", 2, 110),
            new RoomInventory("SUITE", 3, 220)
    };

    private record RoomInventory(String type, int floor, int nightlyRate) { }

    private void seedRooms(Connection conn) throws SQLException {
        conn.setAutoCommit(false);
        try (PreparedStatement updateRate = conn.prepareStatement(
                     "UPDATE room SET price = ? WHERE type = ? COLLATE NOCASE AND price <> ?");
             PreparedStatement countRooms = conn.prepareStatement(
                     "SELECT COUNT(*) FROM room WHERE type = ? COLLATE NOCASE");
             PreparedStatement addRoom = conn.prepareStatement(
                     "INSERT INTO room (room_number, type, price) "
                             + "SELECT ?, ?, ? WHERE NOT EXISTS (SELECT 1 FROM room WHERE room_number = ?)")) {
            for (RoomInventory target : ROOM_INVENTORY) {
                updateRate.setInt(1, target.nightlyRate());
                updateRate.setString(2, target.type());
                updateRate.setInt(3, target.nightlyRate());
                updateRate.executeUpdate();

                countRooms.setString(1, target.type());
                int roomCount;
                try (ResultSet result = countRooms.executeQuery()) {
                    result.next();
                    roomCount = result.getInt(1);
                }

                int floorBase = target.floor() * 100;
                for (int number = floorBase + 1; number < floorBase + 100 && roomCount < ROOMS_PER_TYPE; number++) {
                    String roomNumber = Integer.toString(number);
                    addRoom.setString(1, roomNumber);
                    addRoom.setString(2, target.type());
                    addRoom.setInt(3, target.nightlyRate());
                    addRoom.setString(4, roomNumber);
                    roomCount += addRoom.executeUpdate();
                }
                if (roomCount < ROOMS_PER_TYPE) {
                    throw new SQLException("There are not enough room numbers for " + target.type() + ".");
                }
            }
            conn.commit();
        } catch (SQLException failure) {
            try {
                conn.rollback();
            } catch (SQLException rollbackFailure) {
                failure.addSuppressed(rollbackFailure);
                close();
            }
            throw failure;
        } finally {
            if (!conn.isClosed()) {
                conn.setAutoCommit(true);
            }
        }
    }

    public synchronized void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.out.println("Warning: could not close database: " + e.getMessage());
        }
    }
}
