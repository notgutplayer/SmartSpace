package com.mycompany.smartspace.controller;

import com.mycompany.smartspace.model.SmartSpaceException;
import com.mycompany.smartspace.model.SpaceManager;
import com.mycompany.smartspace.view.GuiView;
import java.awt.event.ActionEvent;
import java.util.List;
import lombok.extern.java.Log;

/**
 * Main application controller coordinating interaction between SpaceManager and GuiView.
 * Leverages Lombok @Log to automatically provide a Logger instance.
 * 
 * @author Paweł Kłosek
 * @version 3.0
 */
@Log
public class MainController {
    
    private final SpaceManager model = new SpaceManager();
    private final GuiView view = new GuiView();
    
    /**
     * Constructs MainController.
     */
    public MainController() {}
    
    /**
     * Starts execution, applies CLI arguments (now as a Collection) as initial values, and launches the GUI.
     * 
     * @param args Command-line arguments passed to the program converted to a List.
     */
    public void start(List<String> args) {
        if (args != null && args.size() == 4) {
            view.setInitialInputValues(args.get(0), args.get(1), args.get(2), args.get(3));
        } else if (args != null && !args.isEmpty()) {
            log.warning("Invalid number of CLI arguments provided. Exactly 4 arguments are expected.");
            view.showErrorDialog("Invalid number of CLI arguments provided (" + args.size() + "). Exactly 4 arguments are expected.");
        }
        
        view.setAddButtonListener((ActionEvent e) -> {
            handleAddReservation();
        });
        
        view.updateReservationsDisplay(model.getReservations());
        view.setVisible(true);
    }

    /**
     * Handles the logic when the add button is clicked in the GUI.
     * Exceptions are reported graphically and logged using Lombok generated logger.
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
            log.info(() -> "Successfully added reservation for resource: " + resourceId);
            
        } catch (NumberFormatException ex) {
            view.showErrorDialog("Hours must be valid integer values.");
            log.warning(() -> "Failed to parse hours: " + ex.getMessage());
        } catch (SmartSpaceException ex) {
            view.showErrorDialog(ex.getMessage());
            log.warning(() -> "Business logic error during reservation: " + ex.getMessage());
        }
    }
}