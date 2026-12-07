package ui;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.util.List;
import java.util.regex.Pattern;

/** Filters the table view while keeping the loaded records available to other actions. */
final class TableLookup {
    private final TableRowSorter<TableModel> rows;
    private final JTextField search;
    private final JLabel count;
    private final String recordName;
    private final int[] searchColumns;
    private RowFilter<TableModel, Integer> valueFilter;

    TableLookup(JTable table, JTextField search, JLabel count, String recordName, int... searchColumns) {
        this.search = search;
        this.count = count;
        this.recordName = recordName;
        this.searchColumns = searchColumns;
        rows = new TableRowSorter<>(table.getModel());
        for (int column = 0; column < table.getColumnCount(); column++) {
            rows.setSortable(column, false);
        }
        table.setRowSorter(rows);

        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                apply();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                apply();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                apply();
            }
        });
    }

    void filterByValue(int column, String value) {
        valueFilter = value == null ? null : RowFilter.regexFilter("^" + Pattern.quote(value) + "$", column);
        apply();
    }

    void updateCount() {
        int total = rows.getModelRowCount();
        int visible = rows.getViewRowCount();
        String name = total == 1 ? recordName : recordName + "s";
        if (visible == total) {
            count.setText(total + " " + name);
        } else {
            count.setText(visible + " of " + total + " " + name);
        }
    }

    private void apply() {
        String query = search.getText().strip();
        RowFilter<TableModel, Integer> filter = valueFilter;
        if (!query.isEmpty()) {
            RowFilter<TableModel, Integer> text = RowFilter.regexFilter("(?iu)" + Pattern.quote(query), searchColumns);
            filter = valueFilter == null ? text : RowFilter.andFilter(List.of(text, valueFilter));
        }
        rows.setRowFilter(filter);
        updateCount();
    }
}
