package ui;

import exception.CustomerNotFoundException;
import model.Customer;
import model.Room;
import service.CustomerService;
import service.ReservationService;
import util.BackgroundTask;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;

/**
 * Bahodirova Sugdiyona U2510033 (GUI) - "Rooms" tab: search available rooms and reserve one.
 * Swing components: JTextField, JComboBox, JButton, JTable, JLabel, JPanel.
 * Events: ActionListener (buttons), KeyListener (Enter key), MouseAdapter (double-click).
 * Layout managers: BorderLayout + FlowLayout.
 */
public class RoomsPanel extends JPanel implements Refreshable {
    private final CustomerService customerService;
    private final ReservationService reservationService;

    private final JTextField checkInField = new JTextField(LocalDate.now().plusDays(1).toString(), 9);
    private final JTextField checkOutField = new JTextField(LocalDate.now().plusDays(3).toString(), 9);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Any", "STANDARD", "DELUXE", "SUITE"});
    private final JTextField maxPriceField = new JTextField("0", 5);
    private final JButton searchButton = new JButton("Search");
    private final JButton reserveButton = new JButton("Reserve selected room");
    private final DefaultTableModel tableModel =
            GuiUtil.readOnlyModel("ID", "Room", "Type", "Price / night", "Amenities");
    private final JTable table = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel("Choose dates and click Search.");

    public RoomsPanel(CustomerService customerService, ReservationService reservationService) {
        this.customerService = customerService;
        this.reservationService = reservationService;
        buildLayout();
        addListeners();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(5, 5));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Check-in:"));
        top.add(checkInField);
        top.add(new JLabel("Check-out:"));
        top.add(checkOutField);
        top.add(new JLabel("Type:"));
        top.add(typeBox);
        top.add(new JLabel("Max price (0 = any):"));
        top.add(maxPriceField);
        top.add(searchButton);
        add(top, BorderLayout.NORTH);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(reserveButton);
        bottom.add(statusLabel);
        add(bottom, BorderLayout.SOUTH);
    }

    private void addListeners() {
        searchButton.addActionListener(e -> search());
        reserveButton.addActionListener(e -> reserve());

        // Key event: pressing Enter inside the price box also searches
        maxPriceField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    search();
                }
            }
        });

        // Mouse event: double-click a row to reserve it
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    reserve();
                }
            }
        });
    }

    @Override
    public void refresh() {
        search();
    }

    /** Reads the form, then runs the search in the background thread. */
    private void search() {
        LocalDate[] range = GuiUtil.parseRange(this, checkInField.getText(), checkOutField.getText());
        if (range == null) {
            return;
        }
        double maxPrice;
        try {
            maxPrice = Double.parseDouble(maxPriceField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Max price must be a number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        final double finalMaxPrice = maxPrice;
        final String type = "Any".equals(typeBox.getSelectedItem()) ? "" : (String) typeBox.getSelectedItem();
        final LocalDate in = range[0];
        final LocalDate out = range[1];

        searchButton.setEnabled(false);          // stop double-clicks while searching
        statusLabel.setText("Searching...");

        BackgroundTask.run(
                () -> reservationService.searchAvailableRooms(in, out, type, finalMaxPrice),   // background thread
                rooms -> {                                                                      // Swing thread
                    tableModel.setRowCount(0);
                    for (Room r : rooms) {
                        tableModel.addRow(new Object[]{r.getRoomId(), r.getRoomNumber(), r.getType(),
                                String.format("$%.2f", r.getPricePerNight()), r.getAmenities()});
                    }
                    statusLabel.setText(rooms.size() + " room(s) available.");
                    searchButton.setEnabled(true);
                },
                ex -> {
                    statusLabel.setText("Search failed.");
                    searchButton.setEnabled(true);
                    GuiUtil.showError(this, ex);
                });
    }

    /** Asks which customer, then creates the reservation in the background thread. */
    private void reserve() {
        Integer roomId = GuiUtil.selectedId(table);
        if (roomId == null) {
            GuiUtil.showInfo(this, "Select a room in the table first.");
            return;
        }
        LocalDate[] range = GuiUtil.parseRange(this, checkInField.getText(), checkOutField.getText());
        if (range == null) {
            return;
        }
        final LocalDate in = range[0];
        final LocalDate out = range[1];

        // Step 1: load the customers (background), Step 2: let the user pick one, Step 3: create the booking
        BackgroundTask.run(
                customerService::getAllCustomers,
                customers -> {
                    if (customers.isEmpty()) {
                        GuiUtil.showInfo(this, "There are no customers yet. Add one in the Customers tab first.");
                        return;
                    }
                    JComboBox<Customer> customerBox = new JComboBox<>(customers.toArray(new Customer[0]));
                    int answer = JOptionPane.showConfirmDialog(this, customerBox, "Choose customer",
                            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                    if (answer != JOptionPane.OK_OPTION) {
                        return;
                    }
                    Customer customer = (Customer) customerBox.getSelectedItem();
                    BackgroundTask.run(
                            () -> reservationService.createReservation(roomId, customer.getCustomerId(), in, out),
                            reservation -> {
                                GuiUtil.showInfo(this, "Reservation created!\n" + reservation);
                                search();   // reload: this room is no longer available
                            },
                            ex -> GuiUtil.showError(this, ex));
                },
                ex -> GuiUtil.showError(this, ex));
    }
}
