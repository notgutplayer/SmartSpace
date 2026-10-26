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
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Graphical User Interface view using Swing components for the SmartSpace application.
 * 
 * @author Paweł Kłosek
 * @version 2.0
 */
public class GuiView extends JFrame{
    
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
    
    /** Text area that displays the list of all current reservatons. */
    private final JTextArea displayArea;
    
    /**
     * Constructs the GUI, sets up layouts, tab order, and accessibility features.
     */
    public GuiView(){
        
        setTitle("SmartSpace - Reservation System Prototype");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 2, 5));
        
        JLabel resourceLabel = new JLabel("Resource ID: ");
        resourceLabel.setDisplayedMnemonic(KeyEvent.VK_R);
        resourceField = new JTextField();
        resourceLabel.setLabelFor(resourceField);
        resourceField.setToolTipText("Enter the name of the resource.");
        resourceField.getAccessibleContext().setAccessibleDescription("Input field for the resource identifier.");
        
        JLabel userLabel = new JLabel("User Name: ");
        userLabel.setDisplayedMnemonic(KeyEvent.VK_U);
        userField = new JTextField();
        userLabel.setLabelFor(userField);
        userField.setToolTipText("Enter your user name.");
        userField.getAccessibleContext().setAccessibleDescription("Input field for the user name.");
        
        JLabel startLabel = new JLabel("Start Hour (0-23): ");
        startLabel.setDisplayedMnemonic(KeyEvent.VK_S);
        startHourField = new JTextField();
        startLabel.setLabelFor(startHourField);
        startHourField.setToolTipText("Enter start hour of the reservation.");
        startHourField.getAccessibleContext().setAccessibleDescription("Input field for the start hour reservation.");
        
        JLabel endLabel = new JLabel("End Hour (0-23): ");
        endLabel.setDisplayedMnemonic(KeyEvent.VK_E);
        endHourField = new JTextField();
        endLabel.setLabelFor(endHourField);
        endHourField.setToolTipText("Enter end hour of the reservation.");
        endHourField.getAccessibleContext().setAccessibleDescription("Input field for the end hour reservation.");
        
        addButton = new JButton("Add reservation");
        addButton.setMnemonic(KeyEvent.VK_A);
        addButton.setToolTipText("Click to register a reservation");
        addButton.getAccessibleContext().setAccessibleDescription("Button that submits the new reservation data");
        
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
        
        displayArea = new JTextArea(10, 40);
        displayArea.setEditable(false);
        displayArea.setToolTipText("Displays a list of current reservations");
        displayArea.getAccessibleContext().setAccessibleDescription("Text area showing all active reservations");
        add(new JScrollPane(displayArea), BorderLayout.CENTER);
        
        pack();
        setLocationRelativeTo(null);
    }
    
    /**
     * Attaches a listener to the Add Reservation button.
     * 
     * @param listener Action listener provided by the controller.
     */
    public void setAddButtonListener(ActionListener listener) {
        addButton.addActionListener(listener);
    }

    /**
     * Retrives resource input string.
     * 
     * @return The resource input string. 
     */
    public String getResourceInput() { 
        return resourceField.getText(); 
    }

    /** 
     * Retrives user input string.
     * 
     * @return The user input string. 
     */
    public String getUserInput() { 
        return userField.getText(); 
    }

    /** 
     * Retrives start hour input string.
     * 
     * @return The start hour input string. 
     */
    public String getStartHourInput() { 
        return startHourField.getText(); 
    }

    /** 
     * Retrives end hour input string.
     * 
     * @return The end hour input string. 
     */
    public String getEndHourInput() { 
        return endHourField.getText(); 
    }

    /**
     * Updates the text area with the current list of reservations.
     * 
     * @param reservations List of reservations from the model.
     */
    public void updateReservationsDisplay(List<Reservation> reservations) {
        displayArea.setText(""); 
        if (reservations.isEmpty()) {
            displayArea.append("No reservations registered yet.\n");
        } else {
            for (Reservation res : reservations) {
                displayArea.append(" - " + res.getDetails() + "\n");
            }
        }
    }
    
    /**
     * Clears all input fields and returns focus to the first field.
     */
    public void clearInputs() {
        resourceField.setText("");
        userField.setText("");
        startHourField.setText("");
        endHourField.setText("");
        
        resourceField.requestFocus(); 
    }
}

