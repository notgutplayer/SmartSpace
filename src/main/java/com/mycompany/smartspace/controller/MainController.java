package com.mycompany.smartspace.controller;

import com.mycompany.smartspace.model.ResourceType;
import com.mycompany.smartspace.model.SmartSpaceException;
import com.mycompany.smartspace.model.SpaceManager;
import com.mycompany.smartspace.view.GuiView;
import java.util.List;
import lombok.extern.java.Log;

/**
 * Main application controller coordinating interaction between SpaceManager and GuiView.
 * Must be initialized and executed on the Swing Event Dispatch Thread (EDT).
 *
 * @author Paweł Kłosek
 * @version 3.1
 */
@Log
public class MainController {

    /** Reference to the business model. */
    private final SpaceManager model = new SpaceManager();

    /** Reference to the graphical user interface view. */
    private final GuiView view = new GuiView();

    /**
     * Constructs MainController.
     */
    public MainController() {}

    /**
     * Starts execution, applies CLI arguments as initial values, binds listeners, and displays the GUI.
     *
     * @param args Command-line arguments converted to a List.
     */
    public void start(List<String> args) {
        if (args != null) {
            if (args.size() == 4) {
                view.setInitialInputValues(args.get(0), ResourceType.ROOM, args.get(1), args.get(2), args.get(3));
            } else if (args.size() == 5) {
                ResourceType parsedType = parseResourceType(args.get(4));
                view.setInitialInputValues(args.get(0), parsedType, args.get(1), args.get(2), args.get(3));
            } else if (!args.isEmpty()) {
                log.warning("Invalid number of CLI arguments provided: " + args.size());
                view.showErrorDialog("Invalid number of CLI arguments (" + args.size() + "). Expected 4 (or 5 with resource type).");
            }
        }

        view.setAddButtonListener(e -> handleAddReservation());
        view.setFilterButtonListener(e -> handleFilterReservations());
        view.setResetFilterButtonListener(e -> handleResetFilter());

        view.updateReservationsDisplay(model.getReservations());
        view.setVisible(true);
    }

    /**
     * Parses a CLI string into a ResourceType enum, falling back to OTHER if unrecognized.
     *
     * @param rawType Raw string value from command line.
     * @return Matching {@link ResourceType} constant.
     */
    private ResourceType parseResourceType(String rawType) {
        try {
            return ResourceType.valueOf(rawType.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            log.warning("Unknown resource type in CLI arguments: " + rawType + ". Defaulting to OTHER.");
            return ResourceType.OTHER;
        }
    }

    /**
     * Handles the logic when the add button is clicked in the GUI.
     */
    private void handleAddReservation() {
        try {
            String resourceId = view.getResourceInput();
            ResourceType resourceType = view.getSelectedResourceType();
            String user = view.getUserInput();
            int startHour = Integer.parseInt(view.getStartHourInput().trim());
            int endHour = Integer.parseInt(view.getEndHourInput().trim());

            model.addReservation(resourceId, resourceType, user, startHour, endHour);
            view.clearFilterInput();
            view.updateReservationsDisplay(model.getReservations());
            view.clearInputs();
            view.showInfoDialog("Reservation successfully registered!");
            log.info("Registered reservation for resource: " + resourceId + " [" + resourceType + "]");

        } catch (NumberFormatException ex) {
            view.showErrorDialog("Hours must be valid integer values.");
            log.warning("Failed to parse hours: " + ex.getMessage());
        } catch (SmartSpaceException ex) {
            view.showErrorDialog(ex.getMessage());
            log.warning("Business logic error during reservation: " + ex.getMessage());
        }
    }

    /**
     * Applies the resource name filter using stream processing in the model.
     */
    private void handleFilterReservations() {
        String query = view.getFilterInput();
        view.updateReservationsDisplay(model.filterReservations(query, null));
    }

    /**
     * Resets the filter and displays all reservations.
     */
    private void handleResetFilter() {
        view.clearFilterInput();
        view.updateReservationsDisplay(model.getReservations());
    }
}