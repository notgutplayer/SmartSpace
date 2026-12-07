package com.mycompany.smartspace.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Reservation#getDetails()} covering valid, boundary,
 * and exception-throwing scenarios.
 *
 * @author Paweł Kłosek
 * @version 4.0
 */
public class ReservationTest {

    /**
     * Verifies standard formatting returned by getDetails().
     */
    @Test
    public void testGetDetailsValid() {
        Reservation res = new Reservation("Room-101", ResourceType.ROOM, "JanKowalski", 9, 11);
        String expected = "Resource: Room-101 (Conference Room) | User: JanKowalski | Hours: 9:00-11:00";

        assertEquals(expected, res.getDetails());
    }

    /**
     * Verifies formatting with boundary hour values (0-24) and empty text fields.
     */
    @Test
    public void testGetDetailsBoundaryValues() {
        Reservation res = new Reservation("", ResourceType.OTHER, "", 0, 24);
        String expected = "Resource:  (Other Resource) | User:  | Hours: 0:00-24:00";

        assertEquals(expected, res.getDetails());
    }

    /**
     * Verifies NullPointerException when getDetails() is called on a reservation with null ResourceType.
     */
    @Test
    public void testGetDetailsNullResourceTypeThrowsNPE() {
        Reservation res = new Reservation("Room-101", null, "Jan", 9, 11);

        assertThrows(NullPointerException.class, res::getDetails);
    }
}