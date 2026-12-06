package com.mycompany.smartspace.view;

import com.mycompany.smartspace.model.Reservation;
import com.mycompany.smartspace.model.ResourceType;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.KeyboardFocusManager;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Graphical User Interface view using Swing components for the SmartSpace application.
 * Implements full keyboard accessibility (including proper Tab traversal out of JTable),
 * enum selection via JComboBox, and collection-backed table rendering.
 *
 * @author Paweł Kłosek
 * @version 3.1
 */
public class GuiView extends JFrame {

    /** Text field for entering the resource identifier. */
    private final JTextField resourceField;

    /** Combo box for selecting the resource category enum. */
    private final JComboBox<ResourceType> resourceTypeCombo;

    /** Text field for entering the name of the user. */
    private final JTextField userField;

    /** Text field for entering the starting hour of the reservation. */
    private final JTextField startHourField;

    /** Text field for entering the ending hour of the reservation. */
    private final JTextField endHourField;

    /** Button that triggers registration of a new reservation. */
    private final JButton addButton;

    /** Text field for filtering displayed reservations by resource name. */
    private final JTextField filterField;

    /** Button that applies the stream filter to the table. */
    private final JButton filterButton;

    /** Button that resets active filters. */
    private final JButton resetFilterButton;

    /** Complex component displaying registered reservations in tabular format. */
    private final JTable reservationsTable;

    /** Table model backing the reservations JTable component. */
    private final DefaultTableModel tableModel;

    /**
     * Constructs the GUI, initializes layout, mnemonics, accessible descriptions, and table focus behavior.
     */
    public GuiView() {
        setTitle("SmartSpace - Reservation Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 6, 6));
        inputPanel.setBorder(BorderFactory.createTitledBorder("New Reservation"));

        JLabel resourceLabel = new JLabel("Resource ID: ");
        resourceLabel.setDisplayedMnemonic(KeyEvent.VK_R);
        resourceField = new JTextField();
        resourceLabel.setLabelFor(resourceField);
        resourceField.setToolTipText("Enter the name of the resource (e.g., Room-101).");
        resourceField.getAccessibleContext().setAccessibleDescription("Input field for the resource identifier.");

        JLabel typeLabel = new JLabel("Resource Type: ");
        typeLabel.setDisplayedMnemonic(KeyEvent.VK_T);
        Vector<ResourceType> types = new Vector<>(List.of(ResourceType.values()));
        resourceTypeCombo = new JComboBox<>(types);
        typeLabel.setLabelFor(resourceTypeCombo);
        resourceTypeCombo.setToolTipText("Select the category of the reserved resource.");
        resourceTypeCombo.getAccessibleContext().setAccessibleDescription("Dropdown list for selecting the resource category.");

        JLabel userLabel = new JLabel("User Name: ");
        userLabel.setDisplayedMnemonic(KeyEvent.VK_U);
        userField = new JTextField();
        userLabel.setLabelFor(userField);
        userField.setToolTipText("Enter the booking user name.");
        userField.getAccessibleContext().setAccessibleDescription("Input field for the user name.");

        JLabel startLabel = new JLabel("Start Hour (0-23): ");
        startLabel.setDisplayedMnemonic(KeyEvent.VK_S);
        startHourField = new JTextField();
        startLabel.setLabelFor(startHourField);
        startHourField.setToolTipText("Enter start hour of the reservation in 24h format.");
        startHourField.getAccessibleContext().setAccessibleDescription("Input field for the reservation start hour.");

        JLabel endLabel = new JLabel("End Hour (1-24): ");
        endLabel.setDisplayedMnemonic(KeyEvent.VK_E);
        endHourField = new JTextField();
        endLabel.setLabelFor(endHourField);
        endHourField.setToolTipText("Enter end hour of the reservation in 24h format.");
        endHourField.getAccessibleContext().setAccessibleDescription("Input field for the reservation end hour.");

        addButton = new JButton("Add reservation");
        addButton.setMnemonic(KeyEvent.VK_A);
        addButton.setToolTipText("Click or press Alt+A to register a new reservation.");
        addButton.getAccessibleContext().setAccessibleDescription("Button that submits the new reservation data.");

        inputPanel.add(resourceLabel);
        inputPanel.add(resourceField);
        inputPanel.add(typeLabel);
        inputPanel.add(resourceTypeCombo);
        inputPanel.add(userLabel);
        inputPanel.add(userField);
        inputPanel.add(startLabel);
        inputPanel.add(startHourField);
        inputPanel.add(endLabel);
        inputPanel.add(endHourField);
        inputPanel.add(new JLabel());
        inputPanel.add(addButton);

        add(inputPanel, BorderLayout.NORTH);

        Vector<String> columnNames = new Vector<>(List.of("Resource", "Type", "User", "Start Hour", "End Hour"));
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reservationsTable = new JTable(tableModel);
        reservationsTable.setToolTipText("Displays confirmed space reservations. Press Tab to move focus to the next control.");
        reservationsTable.getAccessibleContext().setAccessibleDescription("Scrollable table showing reserved resources, categories, users, and hours.");

        reservationsTable.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
        reservationsTable.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);

        JScrollPane scrollPane = new JScrollPane(reservationsTable);
        scrollPane.setToolTipText("Scrollable area holding the reservations table.");
        scrollPane.getAccessibleContext().setAccessibleDescription("Scroll container for the reservations table.");
        add(scrollPane, BorderLayout.CENTER);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filter Reservations"));

        JLabel filterLabel = new JLabel("Search Resource: ");
        filterLabel.setDisplayedMnemonic(KeyEvent.VK_F);
        filterField = new JTextField(15);
        filterLabel.setLabelFor(filterField);
        filterField.setToolTipText("Type part of a resource name to filter displayed rows.");
        filterField.getAccessibleContext().setAccessibleDescription("Input field for filtering reservations by resource name.");

        filterButton = new JButton("Filter");
        filterButton.setMnemonic(KeyEvent.VK_L);
        filterButton.setToolTipText("Filter reservations using stream search.");
        filterButton.getAccessibleContext().setAccessibleDescription("Button that applies the resource filter.");

        resetFilterButton = new JButton("Show All");
        resetFilterButton.setMnemonic(KeyEvent.VK_W);
        resetFilterButton.setToolTipText("Clear filter and show all reservations.");
        resetFilterButton.getAccessibleContext().setAccessibleDescription("Button that clears the filter.");

        filterPanel.add(filterLabel);
        filterPanel.add(filterField);
        filterPanel.add(filterButton);
        filterPanel.add(resetFilterButton);

        add(filterPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    /**
     * Attaches an action listener to the add reservation button.
     *
     * @param listener Action listener supplied by the controller.
     */
    public void setAddButtonListener(ActionListener listener) {
        addButton.addActionListener(listener);
    }

    /**
     * Attaches an action listener to the filter button.
     *
     * @param listener Action listener supplied by the controller.
     */
    public void setFilterButtonListener(ActionListener listener) {
        filterButton.addActionListener(listener);
    }

    /**
     * Attaches an action listener to the reset filter button.
     *
     * @param listener Action listener supplied by the controller.
     */
    public void setResetFilterButtonListener(ActionListener listener) {
        resetFilterButton.addActionListener(listener);
    }

    /**
     * Retrieves the resource input text.
     *
     * @return Resource identifier string.
     */
    public String getResourceInput() {
        return resourceField.getText();
    }

    /**
     * Retrieves the selected resource category enum.
     *
     * @return Selected {@link ResourceType}.
     */
    public ResourceType getSelectedResourceType() {
        return (ResourceType) resourceTypeCombo.getSelectedItem();
    }

    /**
     * Retrieves the user input text.
     *
     * @return User name string.
     */
    public String getUserInput() {
        return userField.getText();
    }

    /**
     * Retrieves the start hour input text.
     *
     * @return Start hour text.
     */
    public String getStartHourInput() {
        return startHourField.getText();
    }

    /**
     * Retrieves the end hour input text.
     *
     * @return End hour text.
     */
    public String getEndHourInput() {
        return endHourField.getText();
    }

    /**
     * Retrieves the filter query text.
     *
     * @return Filter input string.
     */
    public String getFilterInput() {
        return filterField.getText();
    }

    /**
     * Populates input fields with initial values passed via command-line arguments.
     *
     * @param resource Initial resource identifier.
     * @param type     Initial resource category.
     * @param user     Initial user name.
     * @param start    Initial start hour string.
     * @param end      Initial end hour string.
     */
    public void setInitialInputValues(String resource, ResourceType type, String user, String start, String end) {
        resourceField.setText(resource);
        resourceTypeCombo.setSelectedItem(type);
        userField.setText(user);
        startHourField.setText(start);
        endHourField.setText(end);
    }

    /**
     * Updates the JTable with reservation records using a for-each loop.
     *
     * @param reservations List of reservations retrieved from the model.
     */
    public void updateReservationsDisplay(List<Reservation> reservations) {
        tableModel.setRowCount(0);
        // Enhanced for-each loop iterating over the typed collection
        for (Reservation res : reservations) {
            Vector<Object> rowData = new Vector<>(List.of(
                    res.resourceId(),
                    res.resourceType().getDisplayName(),
                    res.user(),
                    res.startHour() + ":00",
                    res.endHour() + ":00"
            ));
            tableModel.addRow(rowData);
        }
    }

    /**
     * Displays an error message dialog graphically.
     *
     * @param errorMessage Description of the error.
     */
    public void showErrorDialog(String errorMessage) {
        JOptionPane.showMessageDialog(this, errorMessage, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Displays an informational message dialog graphically.
     *
     * @param infoMessage Description of the event.
     */
    public void showInfoDialog(String infoMessage) {
        JOptionPane.showMessageDialog(this, infoMessage, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Clears reservation input fields and returns focus to the first field.
     */
    public void clearInputs() {
        resourceField.setText("");
        resourceTypeCombo.setSelectedIndex(0);
        userField.setText("");
        startHourField.setText("");
        endHourField.setText("");
        resourceField.requestFocusInWindow();
    }

    /**
     * Clears the search filter input field.
     */
    public void clearFilterInput() {
        filterField.setText("");
    }
}