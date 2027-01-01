package bikeshare.view;

import bikeshare.model.Item;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * @author Daniel Barretto
 * @author Raghav Tippireddy
 */
public class ItemTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {"Id", "Tag", "Model", "Location", "Rate", "Available"};

    private List<Item> bikes = new ArrayList<>();

    public void setBikes(List<Item> newBikes) {
        bikes = new ArrayList<>(newBikes); // keep our own copy
        fireTableDataChanged(); // tells the table to redraw
    }

    // returns null for a row that doesn't exist, like -1 when nothing is selected
    public Item getBikeAt(int row) {
        if (row < 0 || row >= bikes.size()) {
            return null;
        }
        return bikes.get(row);
    }

    @Override
    public int getRowCount() {
        return bikes.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    // Integer lines the ids up, Boolean shows a check box instead of true/false
    @Override
    public Class<?> getColumnClass(int column) {
        if (column == 0) {
            return Integer.class;
        }
        if (column == 5) {
            return Boolean.class;
        }
        return String.class;
    }

    @Override
    public Object getValueAt(int row, int column) {
        Item b = bikes.get(row);
        switch (column) {
            case 0:
                return b.getId();
            case 1:
                return b.getTag();
            case 2:
                return b.getModel();
            case 3:
                return b.getLocation();
            case 4:
                return String.format("$%.2f", b.getHourlyRate());
            case 5:
                return b.isAvailable();
            default:
                return "";
        }
    }
}
