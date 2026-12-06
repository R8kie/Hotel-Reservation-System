//Shahina
package service;

import model.Reservation;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;


public class ReportService {
    public Path exportReceipt(Reservation r, String fileName) 
        throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("========== HOTEL RECEIPT ==========\n");
        sb.append("Reservation ID : ").append(r.getReservationId()).append('\n');
        sb.append("Customer       : ").append(r.getCustomer().getName()).append('\n');
        sb.append("Email / Phone  : ").append(r.getCustomer().getEmail()).append(" / ")
          .append(r.getCustomer().getPhone()).append('\n');
        sb.append("Room           : ").append(r.getRoom().getRoomNumber())
          .append(" (").append(r.getRoom().getType()).append(")\n");
        sb.append("Check-in       : ").append(r.getCheckIn()).append('\n');
        sb.append("Check-out      : ").append(r.getCheckOut()).append('\n');
        sb.append("Nights         : ").append(r.getNights()).append('\n');
        sb.append(String.format("Rate per night : $%.2f%n", r.getRoom().getPricePerNight()));
        sb.append(String.format("TOTAL (incl. %.0f%% tax, discounts applied): $%.2f%n",
                PriceCalculator.TAX_RATE * 100, r.getTotalCost()));
        sb.append("Status         : ").append(r.getStatus()).append('\n');
        sb.append("===================================\n");
        return Files.writeString(Paths.get(fileName), sb.toString());
    }

    /** Writes a report of all reservations plus the total revenue of ACTIVE ones. */
    public Path exportReport(List<Reservation> reservations, String fileName) throws IOException {
        StringBuilder sb = new StringBuilder("===== RESERVATION REPORT =====\n");
        for (Reservation r : reservations) {
            sb.append(r).append('\n');
        }
        //stream: sum of total cost of ACTIVE bookings only
        double revenue = reservations.stream()
                .filter(Reservation::isActive)
                .mapToDouble(Reservation::getTotalCost)
                .sum();
        //map: room type - revenue (grouping By puts bookings into groups; TreeMap sorts the keys A-Z)
        Map<String, Double> revenueByType = reservations.stream()
                .filter(Reservation::isActive)
                .collect(Collectors.groupingBy(r -> r.getRoom().getType(), TreeMap::new,
                        Collectors.summingDouble(Reservation::getTotalCost)));
        sb.append("\nRevenue by room type:\n");
        for (Map.Entry<String, Double> entry : revenueByType.entrySet()) {
            sb.append(String.format("  %-10s $%.2f%n", entry.getKey(), entry.getValue()));
        }
        sb.append(String.format("%nTotal reservations: %d%nActive revenue: $%.2f%n", reservations.size(), revenue));
        return Files.writeString(Paths.get(fileName), sb.toString());
    }
}
