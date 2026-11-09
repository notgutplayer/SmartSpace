package com.mycompany.smartspace.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.NonNull;

/**
 * Business model managing reservations and detecting schedule conflicts.
 * Uses type-safe collection and Lombok @NonNull annotations.
 * 
 * @author Paweł Kłosek
 * @version 3.0
 */
public class SpaceManager {
    
    /** Internal type-safe collection storing reservations. */
    private final List<Reservation> reservations = new ArrayList<>();
    
    /**
     * Constructs a new SpaceManager with an empty reservation list.
     */
    public SpaceManager() {}
    
    /**
     * Adds a new reservation after validating business rules and schedule conflicts.
     * Lombok @NonNull automatically generates null-checks for the parameters.
     * 
     * @param resourceId                Resource identifier
     * @param user                      Name of the user  
     * @param startHour                 Start hour (inclusive)
     * @param endHour                   End Hour (exclusive)
     * @throws SmartSpaceException      When times are invalid or an overlapping reservation exists. 
     */
    public void addReservation(@NonNull String resourceId, @NonNull String user, int startHour, int endHour) throws SmartSpaceException {
        if (resourceId.trim().isEmpty()) {
            throw new SmartSpaceException("Resource ID cannot be empty");
        }
        if (user.trim().isEmpty()) {
            throw new SmartSpaceException("User cannot be empty");
        }
        if (startHour < 0 || endHour > 24 || startHour >= endHour) {
            throw new SmartSpaceException("Invalid time range");
        }
        
        for (Reservation existing : reservations) {
            if (existing.resourceId().equalsIgnoreCase(resourceId)) {
                boolean overlaps = (startHour < existing.endHour()) && (endHour > existing.startHour());
                if (overlaps) {
                    throw new SmartSpaceException("Time conflict detected for resource " + resourceId + " with existing reservation: " + existing.getDetails());
                }
            }
        }
        
        Reservation newReservation = new Reservation(resourceId, user, startHour, endHour);
        reservations.add(newReservation);
    }
    
    /**
     * Retrieves an unmodifiable view of all reservations.
     * 
     * @return List of current reservations.
     */
    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }
}