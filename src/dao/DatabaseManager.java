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

    /** Creates tables if they don't exist and inserts sample rooms the first time. */
    public void initialize() throws SQLException {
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

    private void seedRooms(Connection conn) throws SQLException {
        try (PreparedStatement count = conn.prepareStatement("SELECT COUNT(*) FROM room");
             ResultSet rs = count.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;   // rooms already exist
            }
        }
        String[][] rooms = {
            {"101", "STANDARD", "60"}, {"102", "STANDARD", "65"},
            {"201", "DELUXE", "110"},  {"202", "DELUXE", "120"},
            {"301", "SUITE", "220"},   {"302", "SUITE", "250"}
        };
        String sql = "INSERT INTO room (room_number, type, price) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (String[] r : rooms) {
                pstmt.setString(1, r[0]);
                pstmt.setString(2, r[1]);
                pstmt.setDouble(3, Double.parseDouble(r[2]));
                pstmt.executeUpdate();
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
