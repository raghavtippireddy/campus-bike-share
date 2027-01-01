package bikeshare.view;

import bikeshare.model.Item;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/**
 * @author Raghav Tippireddy
 * @author Daniel Barretto
 */
public class ItemView extends JFrame {
    private final JTextField tagField = new JTextField(20);
    private final JTextField modelField = new JTextField(20);
    private final JTextField locationField = new JTextField(20);
    private final JTextField rateField = new JTextField(8);
    private final JCheckBox availableBox = new JCheckBox("Available to rent");

    private final JButton createButton = new JButton("Create");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton clearButton = new JButton("Clear");

    private final ItemTableModel tableModel = new ItemTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel(" ");

    public ItemView() {
        super("Campus Bike Share");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // without this the program keeps running after closing
        setLayout(new BorderLayout(8, 8)); // has to be set before adding anything

        // table in the middle so it takes up the extra space
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(4).setMaxWidth(80);
        table.getColumnModel().getColumn(5).setMaxWidth(80);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // form on the right, with a label above every field
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.setBorder(BorderFactory.createTitledBorder("Bike details"));
        form.add(new JLabel("Tag, e.g. B-111:"));
        form.add(tagField);
        form.add(new JLabel("Model:"));
        form.add(modelField);
        form.add(new JLabel("Location:"));
        form.add(locationField);
        form.add(new JLabel("Hourly rate, e.g. 2.50:"));
        form.add(rateField);
        form.add(availableBox);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 4, 4));
        buttons.add(createButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel east = new JPanel(new BorderLayout(4, 4));
        east.add(form, BorderLayout.NORTH);
        east.add(buttons, BorderLayout.SOUTH);
        add(east, BorderLayout.EAST);

        // status line along the bottom
        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        south.add(statusLabel);
        add(south, BorderLayout.SOUTH);

        getRootPane().setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setSize(950, 480);
        setLocationRelativeTo(null); // center on screen
    }

    public void addCreateListener(ActionListener listener) {
        createButton.addActionListener(listener);
    }

    public void addUpdateListener(ActionListener listener) {
        updateButton.addActionListener(listener);
    }

    public void addDeleteListener(ActionListener listener) {
        deleteButton.addActionListener(listener);
    }

    public void addClearListener(ActionListener listener) {
        clearButton.addActionListener(listener);
    }

    public void addSelectionListener(Runnable listener) {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) { // skip the extra events while the mouse is still moving
                listener.run();
            }
        });
    }

    // these return plain text, turning the rate into a number is the controller's job
    public String getTagInput() {
        return tagField.getText();
    }

    public String getModelInput() {
        return modelField.getText();
    }

    public String getLocationInput() {
        return locationField.getText();
    }

    public String getRateInput() {
        return rateField.getText();
    }

    public boolean isAvailableInput() {
        return availableBox.isSelected();
    }

    public void showBikes(List<Item> bikes) {
        tableModel.setBikes(bikes);
    }

    // returns null when no row is selected
    public Item getSelectedBike() {
        return tableModel.getBikeAt(table.getSelectedRow());
    }

    public void fillForm(Item bike) {
        tagField.setText(bike.getTag());
        modelField.setText(bike.getModel());
        locationField.setText(bike.getLocation());
        rateField.setText(String.format("%.2f", bike.getHourlyRate()));
        availableBox.setSelected(bike.isAvailable());
    }

    public void clearForm() {
        table.clearSelection();
        tagField.setText("");
        modelField.setText("");
        locationField.setText("");
        rateField.setText("");
        availableBox.setSelected(false);
        tagField.requestFocusInWindow();
    }

    public void showMessage(String message) {
        statusLabel.setForeground(new Color(0, 110, 0));
        statusLabel.setText(message);
    }

    public void showError(String message) {
        statusLabel.setForeground(Color.RED.darker());
        statusLabel.setText(message);
    }

    // a pop-up for problems the user can't miss, like the bike file not opening
    public void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Campus Bike Share",
                JOptionPane.ERROR_MESSAGE);
    }

    // true only if the user clicks Yes
    public boolean confirm(String question) {
        int answer = JOptionPane.showConfirmDialog(this, question,
                "Please confirm", JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }
}
