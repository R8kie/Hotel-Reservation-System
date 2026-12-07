package ui;

import dao.DatabaseManager;
import exception.CustomerNotFoundException;
import exception.InvalidDateRangeException;
import exception.RoomNotAvailableException;
import model.Customer;
import model.Reservation;
import model.Room;
import service.ConsoleNotifier;
import service.CustomerService;
import service.ReportService;
import service.ReservationService;
import util.InputHelper;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**

 * Bahodirova Sugdiyona (GUI / user interface) - OLD console menu (kept as backup, run ui.Main for the GUI), same style as Lab12 and U2510033.
 * This class only talks to the user. All rules live in the service layer.
 * Every menu action is wrapped in try/catch so the program never crashes on bad input.
 */
public class ConsoleMain {
    private static final Scanner scanner = new Scanner(System.in);
    private static final CustomerService customerService = new CustomerService();
    private static final ReservationService reservationService = new ReservationService(customerService);
    private static final ReportService reportService = new ReportService();

    public static void main(String[] args) {
        try {
            DatabaseManager.getInstance().initialize();   // creates hotel.db + tables on first run
        } catch (SQLException e) {
            System.out.println("Cannot open database: " + e.getMessage());
            return;
        }
        reservationService.addListener(new ConsoleNotifier());   // Observer registered

        boolean running = true;
        while (running) {
            printMenu();
            int choice = InputHelper.readInt(scanner, "Enter your choice: ");
            try {
                switch (choice) {
                    case 1 -> searchRooms();
                    case 2 -> createReservation();
                    case 3 -> modifyReservation();
                    case 4 -> cancelReservation();
                    case 5 -> viewReservations();
                    case 6 -> customerMenu();
                    case 7 -> exportReceipt();
                    case 8 -> exportReport();
                    case 0 -> {
                        running = false;
                        System.out.println("Exiting program. Goodbye!");
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (InvalidDateRangeException | RoomNotAvailableException | CustomerNotFoundException e) {
                System.out.println("Error: " + e.getMessage());          // our custom exceptions
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());  // validation errors
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            }
        }
        DatabaseManager.getInstance().close();
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n=== Hotel Reservation System ===");
        System.out.println("1. Search available rooms");
        System.out.println("2. Create reservation");
        System.out.println("3. Modify reservation");
        System.out.println("4. Cancel reservation");
        System.out.println("5. View all reservations");
        System.out.println("6. Customer management");
        System.out.println("7. Export receipt");
        System.out.println("8. Export report");
        System.out.println("0. Exit");
    }

    // ---------- Rooms / reservations ----------

    private static void searchRooms() throws SQLException, InvalidDateRangeException {
        LocalDate in = InputHelper.readDate(scanner, "Check-in");
        LocalDate out = InputHelper.readDate(scanner, "Check-out");
        String type = InputHelper.readString(scanner, "Room type (STANDARD/DELUXE/SUITE, Enter = any): ");
        double maxPrice = InputHelper.readMaxPrice(scanner, "Max price per night (0 = no limit): ");

        List<Room> rooms = reservationService.searchAvailableRooms(in, out, type, maxPrice);
        if (rooms.isEmpty()) {
            System.out.println("No rooms available for these filters.");
        } else {
            System.out.println("\n--- Available Rooms ---");
            for (Room r : rooms) {
                System.out.println("ID " + r.getRoomId() + " -> " + r);
            }
        }
    }

    private static void createReservation()
            throws SQLException, InvalidDateRangeException, RoomNotAvailableException, CustomerNotFoundException {
        int customerId = InputHelper.readInt(scanner, "Customer ID (add one in menu 6 first): ");
        int roomId = InputHelper.readInt(scanner, "Room ID (see menu 1): ");
        LocalDate in = InputHelper.readDate(scanner, "Check-in");
        LocalDate out = InputHelper.readDate(scanner, "Check-out");

        Reservation r = reservationService.createReservation(roomId, customerId, in, out);
        System.out.println("Reservation created: " + r);
    }

    private static void modifyReservation()
            throws SQLException, InvalidDateRangeException, RoomNotAvailableException {
        int id = InputHelper.readInt(scanner, "Reservation ID to modify: ");
        LocalDate in = InputHelper.readDate(scanner, "New check-in");
        LocalDate out = InputHelper.readDate(scanner, "New check-out");
        Reservation r = reservationService.modifyReservation(id, in, out);
        System.out.println("Updated: " + r);
    }

    private static void cancelReservation() throws SQLException {
        int id = InputHelper.readInt(scanner, "Reservation ID to cancel: ");
        reservationService.cancelReservation(id);
    }

    private static void viewReservations() throws SQLException {
        List<Reservation> all = reservationService.getAllReservations();
        if (all.isEmpty()) {
            System.out.println("No reservations yet.");
        } else {
            System.out.println("\n--- All Reservations ---");
            for (Reservation r : all) {
                System.out.println(r);
            }
        }
    }

    // ---------- Customers ----------

    private static void customerMenu() throws SQLException, CustomerNotFoundException {
        System.out.println("\n--- Customer Menu ---");
        System.out.println("1. Add  2. Edit  3. Delete  4. List  5. Booking history");
        int choice = InputHelper.readInt(scanner, "Enter choice: ");
        switch (choice) {
            case 1 -> {
                String name = InputHelper.readString(scanner, "Name: ");
                String email = InputHelper.readString(scanner, "Email: ");
                String phone = InputHelper.readString(scanner, "Phone: ");
                Customer c = customerService.addCustomer(name, email, phone);
                System.out.println("Customer added with ID " + c.getCustomerId());
            }
            case 2 -> {
                int id = InputHelper.readInt(scanner, "Customer ID to edit: ");
                String name = InputHelper.readString(scanner, "New name: ");
                String email = InputHelper.readString(scanner, "New email: ");
                String phone = InputHelper.readString(scanner, "New phone: ");
                customerService.updateCustomer(id, name, email, phone);
                System.out.println("Customer updated.");
            }
            case 3 -> {
                int id = InputHelper.readInt(scanner, "Customer ID to delete: ");
                if (customerService.deleteCustomer(id)) {
                    System.out.println("Customer deleted.");
                } else {
                    System.out.println("Cannot delete: customer has active reservations.");
                }
            }
            case 4 -> {
                List<Customer> all = customerService.getAllCustomers();
                if (all.isEmpty()) {
                    System.out.println("No customers yet.");
                }
                for (Customer c : all) {
                    System.out.println(c);
                }
            }
            case 5 -> {
                int id = InputHelper.readInt(scanner, "Customer ID: ");
                customerService.getCustomer(id);   // throws if the ID does not exist
                List<Reservation> history = reservationService.getCustomerHistory(id);
                if (history.isEmpty()) {
                    System.out.println("No bookings for this customer.");
                }
                for (Reservation r : history) {
                    System.out.println(r);
                }
            }
            default -> System.out.println("Invalid option.");
        }
    }

    // ---------- Export ----------

    private static void exportReceipt() throws SQLException, IOException {
        int id = InputHelper.readInt(scanner, "Reservation ID: ");
        Reservation r = reservationService.getReservation(id);
        Path file = reportService.exportReceipt(r, "receipt_" + id + ".txt");
        System.out.println("Receipt saved to " + file.toAbsolutePath());
    }

    private static void exportReport() throws SQLException, IOException {
        Path file = reportService.exportReport(reservationService.getAllReservations(), "report.txt");
        System.out.println("Report saved to " + file.toAbsolutePath());
    }
}
