package com.mycompany.smartspace.model;

/**
 * Represents a single reservation in the SmartSpace system.
 * Defined as a record per Prototype 3 requirements.
 *
 * @param resourceId    Identifier of the reserved resource (room, desk name).
 * @param user          Name or identifier of the user making the reservation.
 * @param startHour     Start hour of the reservation in 24h format.
 * @param endHour       End hour of the reservation in 24h format.
 * @author Paweł Kłosek
 * @version 3.0
 */
public record Reservation(String resourceId, String user, int startHour, int endHour) {
    
    /**
     * Formats reservation details as a string.
     * 
     * @return String representation of the reservation.
     */
    public String getDetails() {
        return "Resource: " + resourceId + " | User: " + user + " | Hours: " + startHour + ":00-" + endHour + ":00";
    }
}