package ui;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Bahodirova Sygdiyona U2510033 (GUI) - small helpers shared by all panels (no duplicated code). */
final class GuiUtil {
    private GuiUtil() { }

    /** Table model whose cells cannot be edited by typing. */
    static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** Clear error message box (works for our custom exceptions, validation and SQL errors). */
    static void showError(Component parent, Exception e) {
        String message = (e instanceof SQLException) ? "Database error: " + e.getMessage() : e.getMessage();
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Converts two texts to dates. Shows an error box and returns null when a text is invalid.
     * Returns {checkIn, checkOut}.
     */
    static LocalDate[] parseRange(Component parent, String inText, String outText) {
        try {
            return new LocalDate[]{LocalDate.parse(inText.trim()), LocalDate.parse(outText.trim())};
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(parent, "Invalid date. Use the format yyyy-MM-dd, e.g. 2026-12-24.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    /** ID (first column) of the selected row, or null if nothing is selected. */
    static Integer selectedId(JTable table) {
        int row = table.getSelectedRow();
        return row < 0 ? null : (Integer) table.getModel().getValueAt(row, 0);
    }

    /** Text of one cell in the selected row (empty string if nothing selected). */
    static String selectedCell(JTable table, int column) {
        int row = table.getSelectedRow();
        return row < 0 ? "" : String.valueOf(table.getModel().getValueAt(row, column));
    }
}
