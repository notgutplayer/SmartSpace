/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartspace.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Business model managing reservaion and detectiong schedule conflicts.
 * 
 * @author Paweł Kłosek
 * @version 1.0
 */
public class SpaceManager {
    /**Internal collection storing reservations. */
    private List<Reservation> reservations;
    
    /**
     * Constructs a new SpaceManager with an empty reservation list.
     */
    public SpaceManager(){
        this.reservations = new ArrayList<>();
    }
    
    /**
     * Adds a new reservation after validating business rules and schedule conflicts.
     * 
     * @param resourceId                Resource identifier
     * @param user                      Name of the user  
     * @param startHour                 Start hour (inclusive)
     * @param endHour                   End Hour (exclusive)
     * @throws SmartSpaceExcepetion     When id,user,times are invalid or an overlapping reservation exists. 
     */
    public void addReservation(String resourceId, String user, int startHour, int endHour) throws SmartSpaceExcepetion{
        if(resourceId == null || resourceId.trim().isEmpty()){
            throw new SmartSpaceExcepetion("Resource ID cannot be empty");
        }
        if(user == null || user.trim().isEmpty()){
            throw new SmartSpaceExcepetion("User cannot be empty");
        }
        if(startHour < 0 || endHour>24 || startHour >= endHour){
            throw new SmartSpaceExcepetion("Invalid time range");
        }
        
        for(Reservation existing : reservations){
            if(existing.getResourceId().equalsIgnoreCase(resourceId)){
                boolean overlaps = (startHour < existing.getEndHour()) && (endHour > existing.getStartHour());
                if(overlaps){
                    throw new SmartSpaceExcepetion("Time conflict detected for resource " + resourceId + " with existing reservation: " + existing.getDetails());
                }
            }
        }
        
        Reservation newReservation = new Reservation(resourceId,user,startHour,endHour);
        reservations.add(newReservation);
        
    }
    
    /**
     * Retrives an umodifiable view of all reservations.
     * 
     * @return List of current reservations.
     */
    public List<Reservation> getReservations(){
        return Collections.unmodifiableList(reservations);
    }
}
