/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartspace.model;

/**
 * Custom checked exception thrown when a reservation conflict or invalid data occurs.
 * 
 * @author Paweł Kłosek
 * @version 1.0
 */
public class SmartSpaceExcepetion extends Exception{
    /**
     * Constructs a new exception with the specified detail message.
     *
     * @param message Detailed error description.
     */
    
    public SmartSpaceExcepetion(String message){
        super(message);
    }
}
