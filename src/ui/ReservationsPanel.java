package ui;

import model.Reservation;
import service.ReportService;
import service.ReservationListener;
import service.ReservationService;
import util.BackgroundTask;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Bahodirova Sugdiyona U2510033 (GUI) - "Reservations" tab: list, modify, cancel, export.
 * This panel is also an OBSERVER (Teammate 4's ReservationListener):
 * whenever a booking is created/changed/cancelled anywhere, the table reloads itself.
 */
public class ReservationsPanel extends JPanel implements Refreshable, ReservationListener {
    private final ReservationService reservationService;
    private final ReportService reportService;

    private final DefaultTableModel tableModel = GuiUtil.readOnlyModel(
            "ID", "Room", "Customer", "Check-in", "Check-out", "Nights", "Total", "Status");
    private final JTable table = new JTable(tableModel);
    private final JLabel statusLabel = GuiUtil.text("Loading reservations...", GuiUtil.MUTED, 13f, Font.PLAIN);
    private final TableLookup lookup;
    private List<Reservation> current = new ArrayList<>();   // last loaded list (used for the report)

    public ReservationsPanel(ReservationService reservationService, ReportService reportService) {
        this.reservationService = reservationService;
        this.reportService = reportService;

        GuiUtil.page(this);
        GuiUtil.styleTable(table, 43, 148, 126, 105, 105, 59, 81, 91);
        JTextField search = new JTextField(21);
        JComboBox<String> status = new JComboBox<>(new String[]{"All statuses", "Active", "Cancelled"});
        lookup = new TableLookup(table, search, statusLabel, "reservation", 0, 1, 2);
        status.addActionListener(event -> {
            String selected = (String) status.getSelectedItem();
            lookup.filterByValue(7, status.getSelectedIndex() > 0 ? selected.toUpperCase(Locale.ROOT) : null);
        });
        JPanel filters = GuiUtil.transparent(new BorderLayout(10, 0));
        filters.add(GuiUtil.field("Guest, room, or booking ID", search), BorderLayout.CENTER);
        filters.add(GuiUtil.field("Status", status), BorderLayout.EAST);

        JButton modifyButton = new JButton("Modify dates");
        JButton cancelButton = new JButton("Cancel reservation");
        JButton receiptButton = new JButton("Export receipt");
        JButton reportButton = new JButton("Export full report");
        GuiUtil.styleButton(modifyButton, GuiUtil.ButtonStyle.SECONDARY);
        GuiUtil.styleButton(cancelButton, GuiUtil.ButtonStyle.DANGER);
        GuiUtil.styleButton(receiptButton, GuiUtil.ButtonStyle.SECONDARY);
        GuiUtil.styleButton(reportButton, GuiUtil.ButtonStyle.PRIMARY);
        add(GuiUtil.pageHeader("Reservations", "Review bookings, update dates, or export a report."), BorderLayout.NORTH);
        add(GuiUtil.tableCard("Booking register", table, statusLabel,
                GuiUtil.actions(modifyButton, cancelButton, receiptButton, reportButton), filters), BorderLayout.CENTER);

        modifyButton.addActionListener(e -> modifyReservation());
        cancelButton.addActionListener(e -> cancelReservation());
        receiptButton.addActionListener(e -> exportReceipt());
        reportButton.addActionListener(e -> exportReport());
    }

    @Override
    public void refresh() {
        BackgroundTask.run(reservationService::getAllReservations, list -> {
            current = list;
            tableModel.setRowCount(0);
            for (Reservation r : list) {
                tableModel.addRow(new Object[]{r.getReservationId(),
                        r.getRoom().getRoomNumber() + " (" + r.getRoom().getType() + ")",
                        r.getCustomer().getName(), r.getCheckIn().toString(), r.getCheckOut().toString(),
                        r.getNights(), String.format("$%.2f", r.getTotalCost()), r.getStatus()});
            }
            lookup.updateCount();
        }, ex -> {
            statusLabel.setText("Could not load reservations.");
            GuiUtil.showError(this, ex);
        });
    }

    // ----- Observer methods: called from the db-worker thread, so we jump to the Swing thread -----
    @Override
    public void onReservationCreated(Reservation reservation) {
        SwingUtilities.invokeLater(this::refresh);
    }

    @Override
    public void onReservationModified(Reservation reservation) {
        SwingUtilities.invokeLater(this::refresh);
    }

    @Override
    public void onReservationCancelled(Reservation reservation) {
        SwingUtilities.invokeLater(this::refresh);
    }

    private void modifyReservation() {
        Integer id = GuiUtil.selectedId(table);
        if (id == null) {
            GuiUtil.showInfo(this, "Select a reservation first.");
            return;
        }
        JTextField inField = new JTextField(GuiUtil.selectedCell(table, 3), 10);
        JTextField outField = new JTextField(GuiUtil.selectedCell(table, 4), 10);
        JPanel form = GuiUtil.transparent(new GridLayout(1, 2, 12, 0));
        form.add(GuiUtil.field("Check-in (yyyy-MM-dd)", inField));
        form.add(GuiUtil.field("Check-out (yyyy-MM-dd)", outField));

        int answer = JOptionPane.showConfirmDialog(this, form, "Modify reservation #" + id,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        LocalDate[] range = GuiUtil.parseRange(this, inField.getText(), outField.getText());
        if (range == null) {
            return;
        }
        BackgroundTask.run(
                () -> reservationService.modifyReservation(id, range[0], range[1]),
                r -> GuiUtil.showInfo(this, "Updated:\n" + r),
                ex -> GuiUtil.showError(this, ex));
    }

    private void cancelReservation() {
        Integer id = GuiUtil.selectedId(table);
        if (id == null) {
            GuiUtil.showInfo(this, "Select a reservation first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Cancel reservation #" + id + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        BackgroundTask.run(
                () -> { reservationService.cancelReservation(id); return "Reservation #" + id + " cancelled."; },
                message -> GuiUtil.showInfo(this, message),
                ex -> GuiUtil.showError(this, ex));
    }

    private void exportReceipt() {
        Integer id = GuiUtil.selectedId(table);
        if (id == null) {
            GuiUtil.showInfo(this, "Select a reservation first.");
            return;
        }
        BackgroundTask.run(
                () -> reportService.exportReceipt(reservationService.getReservation(id), "receipt_" + id + ".txt"),
                path -> GuiUtil.showInfo(this, "Receipt saved to:\n" + path.toAbsolutePath()),
                ex -> GuiUtil.showError(this, ex));
    }

    private void exportReport() {
        final List<Reservation> snapshot = new ArrayList<>(current);
        BackgroundTask.run(
                () -> reportService.exportReport(snapshot, "report.txt"),
                path -> GuiUtil.showInfo(this, "Report saved to:\n" + path.toAbsolutePath()),
                ex -> GuiUtil.showError(this, ex));
    }
}
