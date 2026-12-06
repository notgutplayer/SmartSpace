package com.mycompany.smartspace;

import com.mycompany.smartspace.controller.MainController;
import java.util.Arrays;
import java.util.List;
import javax.swing.SwingUtilities;

/**
 * Main application class and entry point for the SmartSpace system.
 * Schedules GUI creation and controller initialization on the Swing Event Dispatch Thread (EDT).
 *
 * @author Paweł Kłosek
 * @version 3.1
 */
public class SmartSpace {

    /** Default constructor for SmartSpace main class. */
    public SmartSpace() {}

    /**
     * The main entry method of the application.
     * <p>
     * Expected command-line arguments order and format:
     * <ol>
     *   <li>args[0] - Resource identifier (String, e.g., "Room-101")</li>
     *   <li>args[1] - User name (String, e.g., "JanKowalski")</li>
     *   <li>args[2] - Start hour in 24h format (int, range 0-23, e.g., 9)</li>
     *   <li>args[3] - End hour in 24h format (int, range 1-24, e.g., 11)</li>
     *   <li>args[4] - Optional resource type (ROOM, DESK, EQUIPMENT, OTHER)</li>
     * </ol>
     *
     * @param args Command-line arguments passed to the application.
     */
    public static void main(String[] args) {
        List<String> argList = Arrays.asList(args);

        SwingUtilities.invokeLater(() -> {
            MainController controller = new MainController();
            controller.start(argList);
        });
    }
}