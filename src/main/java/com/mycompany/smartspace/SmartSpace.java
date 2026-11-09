package com.mycompany.smartspace;

import com.mycompany.smartspace.controller.MainController;
import java.util.Arrays;
import java.util.List;

/**
 * Main application class and entry point for the SmartSpace system.
 * 
 * @author Paweł Kłosek
 * @version 3.0
 */
public class SmartSpace {
    
    /** Default constructor for SmartSpace main class.*/
    public SmartSpace() {}
    
    /**
     * The main entry method of the application.
     * Converts the mandatory string array into a Collection immediately.
     *
     * @param args Command-line arguments representing resourceId, user, startHour, and endHour.
     */
    public static void main(String[] args) {
        
        MainController controller = new MainController();
        List<String> argList = Arrays.asList(args);
        controller.start(argList);
        
    }
}