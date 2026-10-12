/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartspace.view;

import java.util.List;
import java.util.Scanner;
import com.mycompany.smartspace.model.Reservation;
/**
 * Handles console-based input and presention logic.
 *
 * @author Paweł Kłosek
 * @version 1.0
 */
public class ConsoleView {
    
    /** Scanner for reading interatcive console input.*/
    private Scanner scanner;
    
    /**
     *Constructs the ConsoleView and intializes the scanner.
     */
    public ConsoleView(){
        this.scanner = new Scanner(System.in);
    }
    
    /**
     * Displays a general message to the user.
     * 
     * @param message   Test message to print.
     */
    public void showMessage(String message){
        System.out.println(message);
    }
    
    /**
     * Displays a error message to the user.
     * 
     * @param errorMessage      Error text.
     */
    public void showError(String errorMessage){
        System.err.println("[Error] " + errorMessage);
    }
    
    /**
     * Prompts the user and reads a line of text.
     * 
     * @param prompt    Prompt message shown to the user.
     * @return Line entered by user
     */
    public String promptInput(String prompt){
        System.out.println(prompt+ ": ");
        return scanner.nextLine();
    }
    
    /**
     * Prints all active reservations.
     * 
     * @param reservations  List of reservations to display
     */
    public void displayReservations(List<Reservation> reservations){
        System.out.println("\n=== Current Reservations ===");
        if(reservations.isEmpty()){
            System.out.println("No reservations registered yet");
        }else{
            for(Reservation res : reservations){
                System.out.println(" - " + res.getDetails());
            }
        }
        System.out.println("==================================");
    }
    
}
