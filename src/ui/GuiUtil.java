package ui;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Rectangle;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Bahodirova Sygdiyona U2510033 (GUI) - helpers shared by all panels. */
final class GuiUtil {
    static final Color CANVAS = new Color(0xF8EFF3);
    static final Color INK = new Color(0x392636);
    static final Color MUTED = new Color(0x6C5364);
    static final Color SIDEBAR = new Color(0x40283D);
    static final Color GOLD = new Color(0xF2CBAA);

    private static final Color SURFACE = new Color(0xFFFCFD);
    private static final Color LINE = new Color(0xEAD9E2);
    private static final Color STRIPE = new Color(0xFAF2F6);
    private static final Color SELECTED = new Color(0xF0DDEA);

    private static final Color HEADER_BLUSH = new Color(0xF8DFE8);
    private static final Image LIBRARY_ART = loadLibraryArt();

    enum ButtonStyle {
        PRIMARY(0x793D60, 0x612B4C, 0xFFFFFF, 0x793D60),
        SECONDARY(0xFFFCFD, 0xF4E3ED, 0x603650, 0xEAD9E2),
        DANGER(0xFEF2F2, 0xF5DEDF, 0x8B3948, 0xEBCED3),
        NAVIGATION(0x40283D, 0x593950, 0xF9EEF5, 0x40283D);

        private final Color background;
        private final Color active;
        private final Color foreground;
        private final Color border;

        ButtonStyle(int background, int active, int foreground, int border) {
            this.background = new Color(background);
            this.active = new Color(active);
            this.foreground = new Color(foreground);
            this.border = new Color(border);
        }
    }

    private GuiUtil() { }

    static void installTheme() {
        Font base = UIManager.getFont("Label.font").deriveFont(Font.PLAIN, 14f);
        for (String key : new String[]{"Label", "Button", "ToggleButton", "TextField",
                "ComboBox", "Table", "TableHeader", "OptionPane.message"}) {
            UIManager.put(key + ".font", base);
        }
        UIManager.put("Label.foreground", INK);
        UIManager.put("TextField.foreground", INK);
        UIManager.put("TextField.caretForeground", INK);
        UIManager.put("TextField.selectionBackground", SELECTED);
        UIManager.put("TextField.selectionForeground", INK);
    }

    static JLabel text(String text, Color color, float size, int style) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(label.getFont().deriveFont(style, size));
        return label;
    }

    static void page(JPanel panel) {
        panel.setLayout(new BorderLayout(0, 20));
        panel.setBackground(CANVAS);
        panel.setBorder(BorderFactory.createEmptyBorder(29, 32, 25, 32));
    }

    static JPanel pageHeader(String title, String description) {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                if (LIBRARY_ART == null) {
                    return;
                }
                Graphics2D art = (Graphics2D) graphics.create();
                art.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                double scale = Math.max((double) getWidth() / LIBRARY_ART.getWidth(this),
                        (double) getHeight() / LIBRARY_ART.getHeight(this));
                int width = (int) Math.ceil(LIBRARY_ART.getWidth(this) * scale);
                int height = (int) Math.ceil(LIBRARY_ART.getHeight(this) * scale);
                art.drawImage(LIBRARY_ART, getWidth() - width, (getHeight() - height) / 2, width, height, this);
                art.setPaint(new GradientPaint(getWidth() * 0.40f, 0, HEADER_BLUSH,
                        getWidth() * 0.76f, 0, new Color(0xF8, 0xDF, 0xE8, 0)));
                art.fillRect(0, 0, getWidth(), getHeight());
                art.dispose();
            }
        };
        header.setBackground(HEADER_BLUSH);
        header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(0, 23, 0, 19)));
        header.setPreferredSize(new Dimension(0, 124));

        JPanel copy = transparent(new BorderLayout(0, 6));
        JLabel heading = new JLabel(title);
        heading.setForeground(INK);
        heading.setFont(new Font("Georgia", Font.PLAIN, 34));
        copy.add(heading, BorderLayout.NORTH);
        copy.add(text(description, INK, 14f, Font.PLAIN), BorderLayout.SOUTH);
        JPanel middle = transparent(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints position = new java.awt.GridBagConstraints();
        position.weightx = 1;
        position.anchor = java.awt.GridBagConstraints.LINE_START;
        middle.add(copy, position);
        header.add(middle, BorderLayout.CENTER);
        return header;
    }

    private static Image loadLibraryArt() {
        URL resource = GuiUtil.class.getResource("library-header.jpg");
        return resource == null ? null : new ImageIcon(resource).getImage();
    }

    static JPanel transparent(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    static JPanel card(java.awt.LayoutManager layout, int padding) {
        JPanel card = new JPanel(layout);
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding)));
        return card;
    }

    static JPanel field(String title, JComponent input) {
        JPanel field = transparent(new BorderLayout(0, 6));
        JLabel label = text(title, INK, 13f, Font.BOLD);
        label.setLabelFor(input);
        if (input instanceof JTextField) {
            input.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
                    BorderFactory.createEmptyBorder(5, 9, 5, 9)));
        }
        Dimension size = input.getPreferredSize();
        input.setPreferredSize(new Dimension(size.width, Math.max(size.height, 36)));
        field.add(label, BorderLayout.NORTH);
        field.add(input, BorderLayout.CENTER);
        return field;
    }

    static JPanel actions(AbstractButton... buttons) {
        JPanel actions = transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        for (AbstractButton button : buttons) {
            actions.add(button);
        }
        return actions;
    }

    static void styleButton(AbstractButton button, ButtonStyle style) {
        button.setUI(new BasicButtonUI() {
            @Override
            protected void paintFocus(Graphics graphics, AbstractButton button, Rectangle view,
                                      Rectangle text, Rectangle icon) {
                graphics.setColor(style.foreground);
                graphics.drawRect(3, 3, button.getWidth() - 7, button.getHeight() - 7);
            }
        });
        button.setFont(button.getFont().deriveFont(Font.BOLD, 13f));
        button.setRolloverEnabled(true);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBackground(style.background);
        button.setForeground(style.foreground);
        Border padding = BorderFactory.createEmptyBorder(9, 13, 9, 13);
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(style.border), padding));
        button.getModel().addChangeListener(event -> {
            boolean active = button.getModel().isRollover() || button.getModel().isPressed() || button.isSelected();
            button.setBackground(active ? style.active : style.background);
            button.setForeground(button.isSelected() && style == ButtonStyle.NAVIGATION ? GOLD : style.foreground);
        });
    }

    static JPanel tableCard(String title, JTable table, JLabel status, JPanel actions) {
        return tableCard(title, table, status, actions, null);
    }

    static JPanel tableCard(String title, JTable table, JLabel status, JPanel actions, JComponent filters) {
        JPanel card = card(new BorderLayout(0, 12), 15);
        JLabel heading = text(title, INK, 17f, Font.BOLD);
        heading.setLabelFor(table);
        table.getAccessibleContext().setAccessibleName(title);
        JPanel top = transparent(new BorderLayout(16, 0));
        top.add(heading, BorderLayout.CENTER);
        if (filters != null) {
            top.add(filters, BorderLayout.EAST);
        }
        card.add(top, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(SURFACE);
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        card.add(scroll, BorderLayout.CENTER);

        JPanel footer = transparent(new BorderLayout(12, 0));
        footer.add(status, BorderLayout.CENTER);
        footer.add(actions, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    static void styleTable(JTable table, int... widths) {
        table.setFont(table.getFont().deriveFont(14f));
        table.setForeground(INK);
        table.setBackground(SURFACE);
        table.setSelectionForeground(INK);
        table.setSelectionBackground(SELECTED);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setRowHeight(37);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 35));
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                setText(String.valueOf(value));
                return this;
            }
        };
        headerRenderer.setBackground(STRIPE);
        headerRenderer.setForeground(MUTED);
        headerRenderer.setFont(header.getFont().deriveFont(Font.BOLD, 12f));
        headerRenderer.setHorizontalAlignment(SwingConstants.LEADING);
        headerRenderer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
                BorderFactory.createEmptyBorder(0, 11, 0, 7)));
        header.setDefaultRenderer(headerRenderer);

        Border cellPadding = BorderFactory.createEmptyBorder(0, 11, 0, 7);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                super.getTableCellRendererComponent(table, value, selected, focused, row, column);
                if (!selected) {
                    setBackground(row % 2 == 0 ? SURFACE : STRIPE);
                }
                if (!focused) {
                    setBorder(cellPadding);
                } else {
                    setBorder(BorderFactory.createCompoundBorder(getBorder(), cellPadding));
                }
                return this;
            }
        });
        for (int index = 0; index < widths.length; index++) {
            TableColumn column = table.getColumnModel().getColumn(index);
            column.setPreferredWidth(widths[index]);
        }
        table.getColumnModel().getColumn(0).setMaxWidth(80);
    }

    /** Table model whose cells cannot be edited by typing. */
    static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    static void showError(Component parent, Exception e) {
        String message = (e instanceof SQLException) ? "Database error: " + e.getMessage() : e.getMessage();
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Converts the form texts to dates and returns null if either is invalid. */
    static LocalDate[] parseRange(Component parent, String inText, String outText) {
        try {
            return new LocalDate[]{LocalDate.parse(inText.trim()), LocalDate.parse(outText.trim())};
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(parent, "Invalid date. Use the format yyyy-MM-dd, e.g. 2026-12-24.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    static Integer selectedId(JTable table) {
        int row = table.getSelectedRow();
        return row < 0 ? null : (Integer) table.getModel().getValueAt(table.convertRowIndexToModel(row), 0);
    }

    static String selectedCell(JTable table, int column) {
        int row = table.getSelectedRow();
        return row < 0 ? "" : String.valueOf(table.getModel().getValueAt(table.convertRowIndexToModel(row), column));
    }
}
