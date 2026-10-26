/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartspace.controller;

import com.mycompany.smartspace.model.SpaceManager;
import com.mycompany.smartspace.view.GuiView;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Main application controller coordinating interaction between SpaceManager (model) and GuiView (view).
 * 
 * @author Paweł Kłosek
 * @version 2.0
 */
public class MainController {
    
    /** Reference to the business model. */
    private SpaceManager model;
    
    /** Reference to the graphical user interface view. */
    private GuiView view;
    
    /**
     * Constructs MainController initializing model and GUI view.
     */
    public MainController() {
        this.model = new SpaceManager();
        this.view = new GuiView();
    }
    
    /**
     * Starts execution, processes CLI arguments if present, and launches the GUI.
     * 
     * @param args Command-line arguments passed to the program.
     */
    public void start(String[] args) {
        if (args != null && args.length == 4) {
            handleCommandLineArguments(args);
        } else if (args != null && args.length > 0) {
            System.err.println("Invalid number of CLI parameters. Launching interactive GUI fallback.");
        }
        
        view.setAddButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAddReservation();
            }
        });
        
        view.updateReservationsDisplay(model.getReservations());
        view.setVisible(true);
    }
    
    /**
     * Processes input provided via command line arguments.
     * 
     * @param args Command-line arguments.
     */
    private void handleCommandLineArguments(String[] args) {
        try {
            String resourceId = args[0];
            String user = args[1];
            int startHour = Integer.parseInt(args[2]);
            int endHour = Integer.parseInt(args[3]);
            
            model.addReservation(resourceId, user, startHour, endHour);
            System.out.println("Successfully registered reservation from CLI parameters.");
        } catch (Exception e) {
            System.err.println("Failed to process CLI parameters: " + e.getMessage());
        }
    }

    /**
     * Handles the logic when the add button is clicked in the GUI.
     * Error handling is minimal as per prototype requirements.
     */
    private void handleAddReservation() {
        try {
            String resourceId = view.getResourceInput();
            String user = view.getUserInput();
            int startHour = Integer.parseInt(view.getStartHourInput());
            int endHour = Integer.parseInt(view.getEndHourInput());
            
            model.addReservation(resourceId, user, startHour, endHour);
            view.updateReservationsDisplay(model.getReservations());
            view.clearInputs();
        } catch (Exception ex) {
            System.err.println("Failed to add reservation: " + ex.getMessage());
        }
    }
    
}