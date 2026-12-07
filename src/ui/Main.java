package ui;

import dao.DatabaseManager;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.sql.SQLException;

/**
 * Bahodirova Sugdiyona U2510033 (GUI) - program entry point (run this class).
 * Creates the database, then opens the window on the Swing thread (SwingUtilities.invokeLater).
 */
public class Main {
    public static void main(String[] args) {
        try {
            DatabaseManager.getInstance().initialize();   // creates hotel.db + tables + sample rooms
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Cannot open database:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());   // native look
        } catch (Exception ignored) {
            // if it fails, Swing simply uses its default look
        }
        SwingUtilities.invokeLater(() -> {
            GuiUtil.installTheme();
            new MainFrame().setVisible(true);
        });
    }
}
