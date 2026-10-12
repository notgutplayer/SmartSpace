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
     * Application entry point.
     * 
     * @param args  Command-line arguments.
     */
    public static void main(String[] args){
        MainController controller = new MainController();
        controller.start(args);
    }
}
