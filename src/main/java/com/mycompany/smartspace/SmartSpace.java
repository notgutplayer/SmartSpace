package com.mycompany.smartspace;

import com.mycompany.smartspace.controller.MainController;

/**
 * Main application class and entry point for the SmartSpace system.
 * 
 * @author Paweł Kłosek
 * @version 1.0
 */
public class SmartSpace{
    
    /** Default constructor for SmartSpace main class.*/
    public SmartSpace(){
        // Explicit default constructor for Javadoc completeness
    }
    
    
    /**
     * The main entry method of the application.
     * <p>
     * Expected command-line arguments order and format:
     * <ol>
     *   <li>args[0] - Resource identifier (String, e.g., "Conference-Room-A")</li>
     *   <li>args[1] - User name (String, e.g., "JohnDoe")</li>
     *   <li>args[2] - Start hour in 24h format (int, range 0-23, e.g., 9)</li>
     *   <li>args[3] - End hour in 24h format (int, range 1-24, e.g., 11)</li>
     * </ol>
     * If arguments are missing or invalid in count, the application falls back to interactive input.
     *
     * @param args Command-line arguments representing resourceId, user, startHour, and endHour.
     */
    public static void main(String[] args){
        MainController controller = new MainController();
        controller.start(args);
    }
}
