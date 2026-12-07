package ui;

import dao.DatabaseManager;
import service.CustomerService;
import service.ReportService;
import service.ReservationService;
import util.BackgroundTask;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Bahodirova Sugdiyona U2510033 (GUI) - main window for rooms, reservations and customers.
 * Creates the services once and gives them to every panel.
 */
public class MainFrame extends JFrame {
    private final CardLayout pages = new CardLayout();
    private final JPanel workspace = new JPanel(pages);
    private final ButtonGroup navigation = new ButtonGroup();

    public MainFrame() {
        super("Hotel Reservation System");

        CustomerService customerService = new CustomerService();
        ReservationService reservationService = new ReservationService(customerService);
        ReportService reportService = new ReportService();

        RoomsPanel roomsPanel = new RoomsPanel(customerService, reservationService);
        ReservationsPanel reservationsPanel = new ReservationsPanel(reservationService, reportService);
        CustomersPanel customersPanel = new CustomersPanel(customerService, reservationService);
        reservationService.addListener(reservationsPanel);

        JPanel sidebar = buildSidebar();
        JToggleButton roomsButton = addPage(sidebar, "Rooms", roomsPanel);
        addPage(sidebar, "Reservations", reservationsPanel);
        addPage(sidebar, "Customers", customersPanel);
        roomsButton.setSelected(true);

        add(sidebar, BorderLayout.WEST);
        add(workspace, BorderLayout.CENTER);

        // Wait for pending database jobs before closing the connection and window.
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                BackgroundTask.shutdownAndWait();
                DatabaseManager.getInstance().close();
                dispose();
            }
        });

        setMinimumSize(new Dimension(1010, 560));
        setSize(1140, 748);
        setLocationRelativeTo(null);
        roomsPanel.refresh();
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(GuiUtil.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(205, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(26, 16, 20, 16));

        JPanel brand = GuiUtil.transparent(new BorderLayout(10, 0));
        brand.setAlignmentX(LEFT_ALIGNMENT);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));
        JLabel mark = GuiUtil.text("H", GuiUtil.SIDEBAR, 23f, Font.BOLD);
        mark.setHorizontalAlignment(SwingConstants.CENTER);
        mark.setFont(new Font("Georgia", Font.BOLD, 23));
        mark.setOpaque(true);
        mark.setBackground(GuiUtil.GOLD);
        mark.setPreferredSize(new Dimension(38, 40));
        brand.add(mark, BorderLayout.WEST);

        JPanel name = GuiUtil.transparent(new BorderLayout(0, 2));
        name.add(GuiUtil.text("Hotel", Color.WHITE, 19f, Font.BOLD), BorderLayout.NORTH);
        name.add(GuiUtil.text("Reservation System", GuiUtil.GOLD, 11f, Font.PLAIN), BorderLayout.CENTER);
        brand.add(name, BorderLayout.CENTER);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(38));
        return sidebar;
    }

    private <T extends JPanel & Refreshable> JToggleButton addPage(JPanel sidebar, String name, T page) {
        workspace.add(page, name);
        JToggleButton button = new JToggleButton(name);
        GuiUtil.styleButton(button, GuiUtil.ButtonStyle.NAVIGATION);
        button.setHorizontalAlignment(SwingConstants.LEADING);
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.addActionListener(event -> {
            pages.show(workspace, name);
            page.refresh();
        });
        navigation.add(button);
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(5));
        return button;
    }
}
