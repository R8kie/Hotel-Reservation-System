package ui;

import model.Customer;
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
import java.awt.FlowLayout;
import java.awt.GridLayout;
import model.Reservation;

/** Bahodirova Sugdiyona U2510033 (GUI) - "Customers" tab: add, edit, delete, booking history. */
public class CustomersPanel extends JPanel implements Refreshable {
    private final CustomerService customerService;
    private final ReservationService reservationService;
    private final DefaultTableModel tableModel = GuiUtil.readOnlyModel("ID", "Name", "Email", "Phone");
    private final JTable table = new JTable(tableModel);

    public CustomersPanel(CustomerService customerService, ReservationService reservationService) {
        this.customerService = customerService;
        this.reservationService = reservationService;

        setLayout(new BorderLayout(5, 5));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton historyButton = new JButton("Booking history");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(historyButton);
        add(buttons, BorderLayout.SOUTH);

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
        }, ex -> GuiUtil.showError(this, ex));
    }

    /** Shows a small form; returns {name, email, phone} or null if the user pressed Cancel. */
    private String[] askCustomerData(String title, String name, String email, String phone) {
        JTextField nameField = new JTextField(name, 20);
        JTextField emailField = new JTextField(email, 20);
        JTextField phoneField = new JTextField(phone, 20);
        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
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
