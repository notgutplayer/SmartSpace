/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartspace.model;

/**
 * Represents a single reservation in the SmartSpace system.
 *
 * @author Paweł Kłosek
 * @version 2.0
 */
public class Reservation {
    /** Identifier of the reserved resource (room, desk name).*/
    private final String resourceId;
    
    /** Name or identifier of the user making the reservation.*/
    private final String user;
    
    /** Start hour of the reservation in 24h format .*/
    private final int startHour;
    
    /** End hour of the reservation in 24h format .*/
    private final int endHour;
    
    
    /**
     * Constructs a new Reservation instance
     * 
     * @param resourceId    Resource identifier
     * @param user          Name of the user       
     * @param startHour     Start hour (inclusive)
     * @param endHour       End Hour (exclusive)
     */
    public Reservation(String resourceId, String user, int startHour, int endHour){
        this.resourceId = resourceId;
        this.user = user;
        this.startHour = startHour;
        this.endHour = endHour;
    } 
    
    
    /**
     * Retrives the resource ID.
     * 
     * @return The resource identifier
     */
    public String getResourceId(){
        return resourceId;
    }
    
    /**
     * Retrives the reservation start hour.
     * 
     * @return Start hour
     */
    public int getStartHour(){
        return startHour;
    }
    
    /**
     * Retrives the reservation end hour.
     * 
     * @return End hour
     */
    public int getEndHour(){
        return endHour;
    }
    
    /**
     *Formats reservation details as a string.
     * 
     * @return String representation of the reservation.
     */
    public String getDetails(){
        return "Resource: " + resourceId + "| User: " + user + "| Hours: " + startHour + ":00-" + endHour +":00";
    }
    
    /**
     * Retrieves the reservation user name.
     * 
     * @return User name string.
     */
    public String getUser() {
        return user;
    }
}
