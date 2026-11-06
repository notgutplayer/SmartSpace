/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartspace.controller;

import com.mycompany.smartspace.model.SmartSpaceException;
import com.mycompany.smartspace.model.SpaceManager;
import com.mycompany.smartspace.view.GuiView;
import java.awt.event.ActionEvent;

/**
 * Main application controller coordinating interaction between SpaceManager (model) and GuiView (view).
 * 
 * @author Paweł Kłosek
 * @version 2.0
 */
public class MainController {
    
    /** Reference to the business model. */
    private final SpaceManager model;
    
    /** Reference to the graphical user interface view. */
    private final GuiView view;
    
    /**
     * Constructs MainController initializing model and GUI view.
     */
    public MainController() {
        this.model = new SpaceManager();
        this.view = new GuiView();
    }
    
    /**
     * Starts execution, applies CLI arguments as initial values, and launches the GUI.
     * 
     * @param args Command-line arguments passed to the program.
     */
    public void start(String[] args) {
        // CLI arguments set initial values of the GUI controls
        if (args != null && args.length == 4) {
            view.setInitialInputValues(args[0], args[1], args[2], args[3]);
        } else if (args != null && args.length > 0) {
            view.showErrorDialog("Invalid number of CLI arguments provided (" + args.length + "). Exactly 4 arguments are expected.");
        }
        
        view.setAddButtonListener((ActionEvent e) -> {
            handleAddReservation();
        });
        
        view.updateReservationsDisplay(model.getReservations());
        view.setVisible(true);
    }

    /**
     * Handles the logic when the add button is clicked in the GUI.
     * Exceptions are reported graphically via dialog windows.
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
            view.showInfoDialog("Reservation successfully registered!");
        } catch (NumberFormatException ex) {
            view.showErrorDialog("Hours must be valid integer values.");
        } catch (SmartSpaceException ex) {
            view.showErrorDialog(ex.getMessage());
        }
    }
}