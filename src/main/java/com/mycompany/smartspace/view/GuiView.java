/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartspace.view;

import com.mycompany.smartspace.model.Reservation;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.JButton;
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
 * Fully compliant with accessibility standards and complex component requirements.
 * 
 * @author Paweł Kłosek
 * @version 2.0
 */
public class GuiView extends JFrame {
    
    /** Text field for entering the resource identifier. */
    private final JTextField resourceField;
    
    /** Text field for entering the name of the user. */
    private final JTextField userField;
    
    /** Text field for entering the starting hour of the reservation. */
    private final JTextField startHourField;
    
    /** Text field for entering the ending hour of the reservation. */
    private final JTextField endHourField;
    
    /** Button that triggers the registration of a new reservation. */
    private final JButton addButton;
    
    /** Complex component displaying registered reservations in a tabular format. */
    private final JTable reservationsTable;
    
    /** Table model backing the reservations JTable component. */
    private final DefaultTableModel tableModel;
    
    /**
     * Constructs the GUI, initializes layout, accessibility, and table components.
     */
    public GuiView() {
        setTitle("SmartSpace - Reservation Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        
        // 1. Resource ID field with mnemonic, label relation, tooltip, and accessible description
        JLabel resourceLabel = new JLabel("Resource ID: ");
        resourceLabel.setDisplayedMnemonic(KeyEvent.VK_R);
        resourceField = new JTextField();
        resourceLabel.setLabelFor(resourceField);
        resourceField.setToolTipText("Enter the name of the resource (e.g., Room-101).");
        resourceField.getAccessibleContext().setAccessibleDescription("Input field for the resource identifier.");
        
        // 2. User Name field with mnemonic, label relation, tooltip, and accessible description
        JLabel userLabel = new JLabel("User Name: ");
        userLabel.setDisplayedMnemonic(KeyEvent.VK_U);
        userField = new JTextField();
        userLabel.setLabelFor(userField);
        userField.setToolTipText("Enter the booking user name.");
        userField.getAccessibleContext().setAccessibleDescription("Input field for the user name.");
        
        // 3. Start Hour field with mnemonic, label relation, tooltip, and accessible description
        JLabel startLabel = new JLabel("Start Hour (0-23): ");
        startLabel.setDisplayedMnemonic(KeyEvent.VK_S);
        startHourField = new JTextField();
        startLabel.setLabelFor(startHourField);
        startHourField.setToolTipText("Enter start hour of the reservation in 24h format.");
        startHourField.getAccessibleContext().setAccessibleDescription("Input field for the reservation start hour.");
        
        // 4. End Hour field with mnemonic, label relation, tooltip, and accessible description
        JLabel endLabel = new JLabel("End Hour (1-24): ");
        endLabel.setDisplayedMnemonic(KeyEvent.VK_E);
        endHourField = new JTextField();
        endLabel.setLabelFor(endHourField);
        endHourField.setToolTipText("Enter end hour of the reservation in 24h format.");
        endHourField.getAccessibleContext().setAccessibleDescription("Input field for the reservation end hour.");
        
        // 5. Add button with mnemonic, tooltip, and accessible description
        addButton = new JButton("Add reservation");
        addButton.setMnemonic(KeyEvent.VK_A);
        addButton.setToolTipText("Click to register a new reservation.");
        addButton.getAccessibleContext().setAccessibleDescription("Button that submits the new reservation data.");
        
        // Adding controls in logical tab order
        inputPanel.add(resourceLabel);
        inputPanel.add(resourceField);
        inputPanel.add(userLabel);
        inputPanel.add(userField);
        inputPanel.add(startLabel);
        inputPanel.add(startHourField);
        inputPanel.add(endLabel);
        inputPanel.add(endHourField);
        inputPanel.add(new JLabel());
        inputPanel.add(addButton);
        
        add(inputPanel, BorderLayout.NORTH);
        
        // Complex component: JTable with scrollable container
        String[] columnNames = {"Resource", "User", "Start Hour", "End Hour"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Table cells are read-only
            }
        };
        reservationsTable = new JTable(tableModel);
        reservationsTable.setToolTipText("Displays all confirmed space reservations.");
        reservationsTable.getAccessibleContext().setAccessibleDescription("Scrollable table showing reserved resources, users, and hours.");
        
        JScrollPane scrollPane = new JScrollPane(reservationsTable);
        scrollPane.setToolTipText("Scrollable area holding the reservations table.");
        scrollPane.getAccessibleContext().setAccessibleDescription("Scroll container for the reservations table.");
        add(scrollPane, BorderLayout.CENTER);
        
        pack();
        setLocationRelativeTo(null);
    }
    
    /**
     * Attaches an action listener to the add button.
     * 
     * @param listener Action listener supplied by the controller.
     */
    public void setAddButtonListener(ActionListener listener) {
        addButton.addActionListener(listener);
    }

    /**
     * Retrieves the resource input text.
     * 
     * @return Resource string.
     */
    public String getResourceInput() { 
        return resourceField.getText(); 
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
     * Populates input fields with initial values passed via command-line arguments.
     * 
     * @param resource Initial resource identifier.
     * @param user     Initial user name.
     * @param start    Initial start hour string.
     * @param end      Initial end hour string.
     */
    public void setInitialInputValues(String resource, String user, String start, String end) {
        resourceField.setText(resource);
        userField.setText(user);
        startHourField.setText(start);
        endHourField.setText(end);
    }

    /**
     * Updates the JTable with current reservation records.
     * 
     * @param reservations List of reservations retrieved from the model.
     */
    public void updateReservationsDisplay(List<Reservation> reservations) {
        tableModel.setRowCount(0); // Clear current rows
        for (Reservation res : reservations) {
            Object[] rowData = {
                res.getResourceId(),
                res.getUser(),
                res.getStartHour() + ":00",
                res.getEndHour() + ":00"
            };
            tableModel.addRow(rowData);
        }
    }
    
    /**
     * Displays an error message dialog graphically.
     * Ensures console remains entirely clean.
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
     * Clears all input fields and refocuses the first field.
     */
    public void clearInputs() {
        resourceField.setText("");
        userField.setText("");
        startHourField.setText("");
        endHourField.setText("");
        resourceField.requestFocus(); 
    }
}