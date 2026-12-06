package ui;

import dao.DatabaseManager;
import service.CustomerService;
import service.ReportService;
import service.ReservationService;
import util.BackgroundTask;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Bahodirova Sugdiyona U2510033 (GUI) - main window: a JTabbedPane with 3 tabs.
 * Creates the services once and gives them to every panel.
 */
public class MainFrame extends JFrame {

    public MainFrame() {
        super("Hotel Reservation System");

        CustomerService customerService = new CustomerService();
        ReservationService reservationService = new ReservationService(customerService);
        ReportService reportService = new ReportService();

        RoomsPanel roomsPanel = new RoomsPanel(customerService, reservationService);
        ReservationsPanel reservationsPanel = new ReservationsPanel(reservationService, reportService);
        CustomersPanel customersPanel = new CustomersPanel(customerService, reservationService);

        // Observer pattern: the reservations tab listens for changes made by any tab
        reservationService.addListener(reservationsPanel);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Rooms", roomsPanel);
        tabs.addTab("Reservations", reservationsPanel);
        tabs.addTab("Customers", customersPanel);
        // reload the data of a tab every time the user opens it
        tabs.addChangeListener(e -> ((Refreshable) tabs.getSelectedComponent()).refresh());
        add(tabs);

        // On close: wait for running database jobs, close the connection, then exit
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                BackgroundTask.shutdownAndWait();
                DatabaseManager.getInstance().close();
                dispose();
            }
        });

        setSize(950, 520);
        setLocationRelativeTo(null);   // center on screen
        customersPanel.refresh();      // preload so the first Reserve click is quick
    }
}
