package com.mycompany.smartspace.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.NonNull;

/**
 * Business model managing reservations, schedule conflict detection, and stream-based filtering.
 * Uses type-safe collections, Java Streams with lambdas, and Lombok @NonNull annotations.
 *
 * @author Paweł Kłosek
 * @version 3.1
 */
public class SpaceManager {

    /** Internal type-safe collection storing confirmed reservations. */
    private final List<Reservation> reservations = new ArrayList<>();

    /**
     * Constructs a new SpaceManager with an empty reservation list.
     */
    public SpaceManager() {}

    /**
     * Adds a new reservation after validating business rules and checking schedule conflicts via Streams.
     *
     * @param resourceId           Resource identifier.
     * @param resourceType         Category of the resource.
     * @param user                 Name of the user.
     * @param startHour            Start hour (inclusive, 0-23).
     * @param endHour              End hour (exclusive, 1-24).
     * @throws SmartSpaceException When input data is invalid or a time conflict occurs.
     */
    public void addReservation(
            @NonNull String resourceId,
            @NonNull ResourceType resourceType,
            @NonNull String user,
            int startHour,
            int endHour) throws SmartSpaceException {

        String trimmedResource = resourceId.trim();
        String trimmedUser = user.trim();

        if (trimmedResource.isEmpty()) {
            throw new SmartSpaceException("Resource ID cannot be empty.");
        }
        if (trimmedUser.isEmpty()) {
            throw new SmartSpaceException("User name cannot be empty.");
        }
        if (startHour < 0 || endHour > 24 || startHour >= endHour) {
            throw new SmartSpaceException("Invalid time range (must be within 0-24 and start < end).");
        }

        Reservation conflict = reservations.stream()
                .filter(existing -> existing.resourceId().equalsIgnoreCase(trimmedResource))
                .filter(existing -> (startHour < existing.endHour()) && (endHour > existing.startHour()))
                .findFirst()
                .orElse(null);

        if (conflict != null) {
            throw new SmartSpaceException(
                    "Time conflict detected for resource " + trimmedResource
                    + " with existing reservation: " + conflict.getDetails());
        }

        reservations.add(new Reservation(trimmedResource, resourceType, trimmedUser, startHour, endHour));
    }

    /**
     * Filters reservations using Java Streams and lambda expressions.
     *
     * @param resourceQuery Optional substring to match against resource ID (case-insensitive).
     * @param typeFilter    Optional resource category filter; {@code null} matches all categories.
     * @return Unmodifiable list of matching reservations.
     */
    public List<Reservation> filterReservations(String resourceQuery, ResourceType typeFilter) {
        String normalizedQuery = (resourceQuery == null) ? "" : resourceQuery.trim().toLowerCase();

        return reservations.stream()
                .filter(res -> normalizedQuery.isEmpty()
                        || res.resourceId().toLowerCase().contains(normalizedQuery))
                .filter(res -> typeFilter == null || res.resourceType() == typeFilter)
                .toList();
    }

    /**
     * Retrieves an unmodifiable view of all reservations.
     *
     * @return Unmodifiable list of current reservations.
     */
    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }
}