/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartspace.controller;

import com.mycompany.smartspace.model.SmartSpaceException;
import com.mycompany.smartspace.model.SpaceManager;
import com.mycompany.smartspace.view.ConsoleView;
/**
 * Main application controller coordinating interaction bettween SpaceManager (model) and ConsoleView (view).
 * 
 * @author Paweł Kłosek
 * @version 1.0
 */
public class MainController {
    /**Refernce to the business model.*/
    private SpaceManager model;
    
    /**Refernce to the user interface view.*/
    private ConsoleView view;
    
    
    /**
     * Constructs MainController initializing model and view.
     */
    public MainController(){
        this.model = new SpaceManager();
        this.view = new ConsoleView();
    }
    

    
    /**
     * Starts execution based on command line parameters or falls back to interactive input.
     * 
     * @param args  Command-line arguments passed to the program.
     */
    public void start(String[] args){
        view.showMessage("Starting SmartSpace Application Prototype... ");
        
        if(args != null && args.length == 4){
            handleCommandLineArguments(args);
        } else {
            if (args != null && args.length > 0) {
                view.showError("Invalid number of parameters provided (" + args.length + "). Exactly 4 arguments required.");
            }
            handleInteractiveInput();
        }
        
        view.displayReservations(model.getReservations());
    }
    
    /**
     * Processes input provided via command line arguments.
     * Expected parameters: [resourceId] [user] [startHour] [endHour]
     * 
     * @param args  Command-line arguments passed to the program.
     */
    private void handleCommandLineArguments(String[] args) {
        view.showMessage("Reading reservation parameters from command line... ");
        try{
            String resourceId = args[0];
            String user = args[1];
            int startHour = Integer.parseInt(args[2]);
            int endHour = Integer.parseInt(args[3]);
            
            model.addReservation(resourceId, user, startHour, endHour);
            view.showMessage("Succesfully registered reservation from CLI parameters. ");
        }catch(NumberFormatException e){
            view.showError("Failed to parse hours from arguments. Expected integers.");
        }catch(SmartSpaceException e){
            view.showError(e.getMessage());
        }
    }

    /**
     * Prompts the user interactive via console CLI arguments are absent.
     */
    private void handleInteractiveInput() {
        view.showMessage("No command line arguments detected. Switching to interactive mode. ");
        try{
            String resourceId = view.promptInput("Enter resource ID: ");
            String user = view.promptInput("Enter user name: ");
            int startHour = Integer.parseInt(view.promptInput("Enter start Hour: "));
            int endHour = Integer.parseInt(view.promptInput("Enter end Hour: "));
            
            model.addReservation(resourceId, user, startHour, endHour);
            view.showMessage("Reservation added successfully");
        }catch(NumberFormatException e){
            view.showError("Failed to parse hours from arguments. Expected integers.");
        }catch(SmartSpaceException e){
            view.showError(e.getMessage());
        }
    }
}
