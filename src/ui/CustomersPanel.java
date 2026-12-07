package ui;

import model.Customer;
import model.Reservation;
import service.CustomerService;
import service.ReservationService;
import util.BackgroundTask;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

/** Bahodirova Sugdiyona U2510033 (GUI) - "Customers" tab: add, edit, delete, booking history. */
public class CustomersPanel extends JPanel implements Refreshable {
    private final CustomerService customerService;
    private final ReservationService reservationService;
    private final DefaultTableModel tableModel = GuiUtil.readOnlyModel("ID", "Name", "Email", "Phone");
    private final JTable table = new JTable(tableModel);
    private final JLabel statusLabel = GuiUtil.text("Loading customers...", GuiUtil.MUTED, 13f, Font.PLAIN);
    private final TableLookup lookup;

    public CustomersPanel(CustomerService customerService, ReservationService reservationService) {
        this.customerService = customerService;
        this.reservationService = reservationService;

        GuiUtil.page(this);
        GuiUtil.styleTable(table, 65, 220, 300, 175);
        JTextField search = new JTextField(24);
        lookup = new TableLookup(table, search, statusLabel, "customer", 0, 1, 2, 3);

        JButton addButton = new JButton("Add customer");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton historyButton = new JButton("Booking history");
        GuiUtil.styleButton(addButton, GuiUtil.ButtonStyle.PRIMARY);
        GuiUtil.styleButton(editButton, GuiUtil.ButtonStyle.SECONDARY);
        GuiUtil.styleButton(deleteButton, GuiUtil.ButtonStyle.DANGER);
        GuiUtil.styleButton(historyButton, GuiUtil.ButtonStyle.SECONDARY);
        add(GuiUtil.pageHeader("Customers", "Manage guest details and view past stays."), BorderLayout.NORTH);
        add(GuiUtil.tableCard("Guest directory", table, statusLabel,
                GuiUtil.actions(historyButton, editButton, deleteButton, addButton),
                GuiUtil.field("Name, email, phone, or guest ID", search)), BorderLayout.CENTER);

        addButton.addActionListener(e -> addCustomer());
        editButton.addActionListener(e -> editCustomer());
        deleteButton.addActionListener(e -> deleteCustomer());
        historyButton.addActionListener(e -> showHistory());
    }

    @Override
    public void refresh() {
        BackgroundTask.run(customerService::getAllCustomers, list -> {
            tableModel.setRowCount(0);
            for (Customer c : list) {
                tableModel.addRow(new Object[]{c.getCustomerId(), c.getName(), c.getEmail(), c.getPhone()});
            }
            lookup.updateCount();
        }, ex -> {
            statusLabel.setText("Could not load customers.");
            GuiUtil.showError(this, ex);
        });
    }

    /** Shows a small form; returns {name, email, phone} or null if the user pressed Cancel. */
    private String[] askCustomerData(String title, String name, String email, String phone) {
        JTextField nameField = new JTextField(name, 20);
        JTextField emailField = new JTextField(email, 20);
        JTextField phoneField = new JTextField(phone, 20);
        JPanel form = GuiUtil.transparent(new GridLayout(3, 1, 0, 9));
        form.add(GuiUtil.field("Name", nameField));
        form.add(GuiUtil.field("Email", emailField));
        form.add(GuiUtil.field("Phone", phoneField));
        int answer = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return null;
        }
        return new String[]{nameField.getText(), emailField.getText(), phoneField.getText()};
    }

    private void addCustomer() {
        String[] data = askCustomerData("Add customer", "", "", "");
        if (data == null) {
            return;
        }
        // validation errors (Validator) come back through the error callback as a message box
        BackgroundTask.run(
                () -> customerService.addCustomer(data[0], data[1], data[2]),
                c -> { GuiUtil.showInfo(this, "Customer added with ID " + c.getCustomerId()); refresh(); },
                ex -> GuiUtil.showError(this, ex));
    }

    private void editCustomer() {
        Integer id = GuiUtil.selectedId(table);
        if (id == null) {
            GuiUtil.showInfo(this, "Select a customer first.");
            return;
        }
        String[] data = askCustomerData("Edit customer #" + id,
                GuiUtil.selectedCell(table, 1), GuiUtil.selectedCell(table, 2), GuiUtil.selectedCell(table, 3));
        if (data == null) {
            return;
        }
        BackgroundTask.run(
                () -> { customerService.updateCustomer(id, data[0], data[1], data[2]); return "Customer updated."; },
                message -> { GuiUtil.showInfo(this, message); refresh(); },
                ex -> GuiUtil.showError(this, ex));
    }

    private void deleteCustomer() {
        Integer id = GuiUtil.selectedId(table);
        if (id == null) {
            GuiUtil.showInfo(this, "Select a customer first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete customer #" + id + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        BackgroundTask.run(
                () -> customerService.deleteCustomer(id),
                deleted -> {
                    GuiUtil.showInfo(this, deleted ? "Customer deleted."
                            : "Cannot delete: this customer has active reservations.");
                    refresh();
                },
                ex -> GuiUtil.showError(this, ex));
    }

    private void showHistory() {
        Integer id = GuiUtil.selectedId(table);
        if (id == null) {
            GuiUtil.showInfo(this, "Select a customer first.");
            return;
        }
        BackgroundTask.run(
                () -> reservationService.getCustomerHistory(id),
                history -> {
                    StringBuilder sb = new StringBuilder();
                    for (Reservation r : history) {
                        sb.append(r).append('\n');
                    }
                    JTextArea area = new JTextArea(history.isEmpty() ? "No bookings for this customer." : sb.toString());
                    area.setEditable(false);
                    JScrollPane scroll = new JScrollPane(area);
                    scroll.setPreferredSize(new Dimension(700, 200));
                    JOptionPane.showMessageDialog(this, scroll, "Booking history", JOptionPane.PLAIN_MESSAGE);
                },
                ex -> GuiUtil.showError(this, ex));
    }
}
