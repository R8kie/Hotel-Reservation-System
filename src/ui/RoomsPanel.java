package ui;

import model.Customer;
import model.Room;
import service.CustomerService;
import service.ReservationService;
import util.BackgroundTask;
import util.Validator;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Bahodirova Sugdiyona U2510033 (GUI) - "Rooms" tab: search available rooms and reserve one.
 * Swing components: JTextField, JComboBox, JButton, JTable, JLabel, JPanel.
 * Events: ActionListener (buttons), MouseAdapter (double-click).
 * Layout managers: BorderLayout and GridLayout.
 */
public class RoomsPanel extends JPanel implements Refreshable {
    private final CustomerService customerService;
    private final ReservationService reservationService;

    private final JTextField checkInField = new JTextField(LocalDate.now().plusDays(1).toString(), 9);
    private final JTextField checkOutField = new JTextField(LocalDate.now().plusDays(3).toString(), 9);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Auto by budget", "STANDARD", "DELUXE", "SUITE"});
    private final JTextField maxPriceField = new JTextField("0", 5);
    private final JButton searchButton = new JButton("Search");
    private final JButton reserveButton = new JButton("Reserve selected room");
    private final DefaultTableModel tableModel =
            GuiUtil.readOnlyModel("ID", "Room", "Type", "Price / night", "Amenities");
    private final JTable table = new JTable(tableModel);
    private final JLabel statusLabel = GuiUtil.text("Searching for rooms...", GuiUtil.MUTED, 13f, Font.PLAIN);
    private SearchForm displayedSearch;

    private record SearchForm(String checkIn, String checkOut, String roomType, String maxPrice) { }

    private SearchForm readSearchForm() {
        String type = typeBox.getSelectedIndex() == 0 ? "" : (String) typeBox.getSelectedItem();
        return new SearchForm(checkInField.getText().strip(), checkOutField.getText().strip(),
                type, maxPriceField.getText().strip());
    }

    public RoomsPanel(CustomerService customerService, ReservationService reservationService) {
        this.customerService = customerService;
        this.reservationService = reservationService;
        buildLayout();
        addListeners();
    }

    private void buildLayout() {
        GuiUtil.page(this);
        GuiUtil.styleTable(table, 55, 90, 120, 120, 400);
        GuiUtil.styleButton(searchButton, GuiUtil.ButtonStyle.PRIMARY);
        GuiUtil.styleButton(reserveButton, GuiUtil.ButtonStyle.PRIMARY);

        JPanel filters = GuiUtil.card(new BorderLayout(12, 0), 15);
        JPanel fields = GuiUtil.transparent(new GridLayout(1, 4, 12, 0));
        fields.add(GuiUtil.field("Check-in", checkInField));
        fields.add(GuiUtil.field("Check-out", checkOutField));
        fields.add(GuiUtil.field("Room type", typeBox));
        fields.add(GuiUtil.field("Max price (0 = any)", maxPriceField));
        checkInField.setToolTipText("Enter a date in yyyy-MM-dd format");
        checkOutField.setToolTipText("Enter a date in yyyy-MM-dd format");
        typeBox.setToolTipText("Auto by budget shows every available room within your nightly limit.");
        maxPriceField.setToolTipText("Enter 0 for all prices, or enter a nightly limit such as 120.50.");
        filters.add(fields, BorderLayout.CENTER);
        JPanel searchAction = GuiUtil.transparent(new BorderLayout());
        searchAction.add(searchButton, BorderLayout.SOUTH);
        filters.add(searchAction, BorderLayout.EAST);

        JPanel top = GuiUtil.transparent(new BorderLayout(0, 15));
        top.add(GuiUtil.pageHeader("Rooms", "Choose your dates and select an available room to reserve."),
                BorderLayout.NORTH);
        top.add(filters, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        add(GuiUtil.tableCard("Available rooms", table, statusLabel, GuiUtil.actions(reserveButton)),
                BorderLayout.CENTER);
    }

    private void addListeners() {
        searchButton.addActionListener(e -> search());
        reserveButton.addActionListener(e -> reserve());

        checkInField.addActionListener(e -> search());
        checkOutField.addActionListener(e -> search());
        maxPriceField.addActionListener(e -> search());

        // Mouse event: double-click a row to reserve it
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.rowAtPoint(e.getPoint()) >= 0) {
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
        if (!searchButton.isEnabled()) {
            return;
        }
        SearchForm form = readSearchForm();
        LocalDate[] range = GuiUtil.parseRange(this, form.checkIn(), form.checkOut());
        if (range == null) {
            return;
        }
        final double maxPrice;
        try {
            maxPrice = Validator.parseMaxPrice(form.maxPrice());
        } catch (IllegalArgumentException ex) {
            displayedSearch = null;
            tableModel.setRowCount(0);
            statusLabel.setText("Enter a valid maximum price.");
            GuiUtil.showError(this, ex);
            maxPriceField.requestFocusInWindow();
            maxPriceField.selectAll();
            return;
        }
        boolean automatic = form.roomType().isEmpty() && maxPrice > 0;
        final LocalDate in = range[0];
        final LocalDate out = range[1];

        searchButton.setEnabled(false);          // stop double-clicks while searching
        statusLabel.setText("Searching for rooms...");
        displayedSearch = null;
        tableModel.setRowCount(0);

        BackgroundTask.run(
                () -> {
                    List<Room> available = reservationService.searchAvailableRooms(in, out, form.roomType(), maxPrice);
                    return automatic ? available.stream()
                            .sorted(Comparator.comparingDouble(Room::getPricePerNight).reversed())
                            .toList() : available;
                },
                rooms -> {
                    searchButton.setEnabled(true);
                    if (!form.equals(readSearchForm())) {
                        statusLabel.setText("Filters changed. Click Search to update the room list.");
                        return;
                    }
                    displayedSearch = form;
                    for (Room r : rooms) {
                        tableModel.addRow(new Object[]{r.getRoomId(), r.getRoomNumber(), r.getType(),
                                String.format(Locale.US, "$%.2f", r.getPricePerNight()), r.getAmenities()});
                    }
                    if (rooms.isEmpty()) {
                        statusLabel.setText(automatic ? "No rooms are available within this nightly budget."
                                : "No rooms match these filters.");
                    } else if (automatic) {
                        Room suggested = rooms.get(0);
                        table.setRowSelectionInterval(0, 0);
                        String types = rooms.stream().map(Room::getType).distinct().collect(Collectors.joining(", "));
                        statusLabel.setText(rooms.size() + (rooms.size() == 1 ? " room" : " rooms")
                                + " (" + types + "). Room " + suggested.getRoomNumber() + " selected.");
                    } else {
                        statusLabel.setText(rooms.size()
                                + (rooms.size() == 1 ? " room available" : " rooms available"));
                    }
                },
                ex -> {
                    statusLabel.setText("Search failed.");
                    searchButton.setEnabled(true);
                    GuiUtil.showError(this, ex);
                });
    }

    /** Asks which customer, then creates the reservation in the background thread. */
    private void reserve() {
        if (displayedSearch != null && !displayedSearch.equals(readSearchForm())) {
            GuiUtil.showInfo(this, "Click Search to update your results before selecting a room.");
            return;
        }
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
