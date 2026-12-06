package com.mycompany.smartspace.model;

/**
 * Represents a single reservation in the SmartSpace system.
 * Defined as an immutable record containing resource metadata and time bounds.
 *
 * @param resourceId   Identifier of the reserved resource (e.g., room or desk name).
 * @param resourceType Category of the reserved resource.
 * @param user         Name or identifier of the user making the reservation.
 * @param startHour    Start hour of the reservation in 24h format (0-23).
 * @param endHour      End hour of the reservation in 24h format (1-24).
 * @author Paweł Kłosek
 * @version 3.1
 */
public record Reservation(
        String resourceId,
        ResourceType resourceType,
        String user,
        int startHour,
        int endHour) {

    /**
     * Formats reservation details as a human-readable string.
     *
     * @return String representation of the reservation.
     */
    public String getDetails() {
        return "Resource: " + resourceId
                + " (" + resourceType.getDisplayName() + ")"
                + " | User: " + user
                + " | Hours: " + startHour + ":00-" + endHour + ":00";
    }
}