package com.mycompany.smartspace.view;

import com.mycompany.smartspace.model.Reservation;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Vector;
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
 * All arrays have been replaced with Collections (Vectors).
 * 
 * @author Paweł Kłosek
 * @version 3.0
 */
public class GuiView extends JFrame {
    
    private final JTextField resourceField;
    private final JTextField userField;
    private final JTextField startHourField;
    private final JTextField endHourField;
    private final JButton addButton;
    private final JTable reservationsTable;
    private final DefaultTableModel tableModel;
    
    /**
     * Constructs the GUI, initializes layout, accessibility, and table components.
     */
    public GuiView() {
        setTitle("SmartSpace - Reservation Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        
        JLabel resourceLabel = new JLabel("Resource ID: ");
        resourceLabel.setDisplayedMnemonic(KeyEvent.VK_R);
        resourceField = new JTextField();
        resourceLabel.setLabelFor(resourceField);
        resourceField.setToolTipText("Enter the name of the resource (e.g., Room-101).");
        resourceField.getAccessibleContext().setAccessibleDescription("Input field for the resource identifier.");
        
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
        addButton.setToolTipText("Click to register a new reservation.");
        addButton.getAccessibleContext().setAccessibleDescription("Button that submits the new reservation data.");
        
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
        
        Vector<String> columnNames = new Vector<>(List.of("Resource", "User", "Start Hour", "End Hour"));
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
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
    
    public void setAddButtonListener(ActionListener listener) {
        addButton.addActionListener(listener);
    }

    public String getResourceInput() { return resourceField.getText(); }
    public String getUserInput() { return userField.getText(); }
    public String getStartHourInput() { return startHourField.getText(); }
    public String getEndHourInput() { return endHourField.getText(); }
    
    public void setInitialInputValues(String resource, String user, String start, String end) {
        resourceField.setText(resource);
        userField.setText(user);
        startHourField.setText(start);
        endHourField.setText(end);
    }

    public void updateReservationsDisplay(List<Reservation> reservations) {
        tableModel.setRowCount(0); 
        for (Reservation res : reservations) {
            Vector<Object> rowData = new Vector<>(List.of(
                res.resourceId(),
                res.user(),
                res.startHour() + ":00",
                res.endHour() + ":00"
            ));
            tableModel.addRow(rowData);
        }
    }
    
    public void showErrorDialog(String errorMessage) {
        JOptionPane.showMessageDialog(this, errorMessage, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void showInfoDialog(String infoMessage) {
        JOptionPane.showMessageDialog(this, infoMessage, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
    
    public void clearInputs() {
        resourceField.setText("");
        userField.setText("");
        startHourField.setText("");
        endHourField.setText("");
        resourceField.requestFocus(); 
    }
}