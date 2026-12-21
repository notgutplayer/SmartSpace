package com.mycompany.smartspace.model;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Parameterized unit tests for {@link Reservation#getDetails()} covering valid,
 * domain-boundary, and exception-throwing scenarios.
 *
 * @author Paweł Kłosek
 * @version 5.1
 */
public class ReservationTest {

    /**
     * Constructs ReservationTest.
     */
    public ReservationTest() {}

    /**
     * Verifies standard {@link Reservation#getDetails()} formatting across all {@link ResourceType} categories.
     *
     * @param resourceId   Resource identifier.
     * @param resourceType Resource category.
     * @param user         User name.
     * @param startHour    Reservation start hour.
     * @param endHour      Reservation end hour.
     * @param expected     Expected formatted details string.
     */
    @ParameterizedTest
    @CsvSource(textBlock = """
            Room-101, ROOM, JanKowalski, 9, 11, Resource: Room-101 (Conference Room) | User: JanKowalski | Hours: 9:00-11:00
            Desk-05, DESK, AnnaNowak, 8, 16, Resource: Desk-05 (Workstation / Desk) | User: AnnaNowak | Hours: 8:00-16:00
            Projector-HD, EQUIPMENT, Piotr, 13, 15, Resource: Projector-HD (Shared Equipment) | User: Piotr | Hours: 13:00-15:00
            Parking-A1, OTHER, Marek, 7, 18, Resource: Parking-A1 (Other Resource) | User: Marek | Hours: 7:00-18:00
            """)
    public void testGetDetailsValid(
            String resourceId,
            ResourceType resourceType,
            String user,
            int startHour,
            int endHour,
            String expected) {

        Reservation res = new Reservation(resourceId, resourceType, user, startHour, endHour);
        assertEquals(expected, res.getDetails(), "Formatted reservation details should match the expected format.");
    }

    /**
     * Supplies reservations with domain boundary hours (0-24, 0-1, 23-24) and empty text fields.
     *
     * @return Stream of test arguments for boundary reservation formatting.
     */
    private static Stream<Arguments> boundaryReservationsProvider() {
        return Stream.of(
                Arguments.of("", ResourceType.OTHER, "", 0, 24,
                        "Resource:  (Other Resource) | User:  | Hours: 0:00-24:00"),
                Arguments.of("Desk-Early", ResourceType.DESK, "UserA", 0, 1,
                        "Resource: Desk-Early (Workstation / Desk) | User: UserA | Hours: 0:00-1:00"),
                Arguments.of("Room-Late", ResourceType.ROOM, "UserB", 23, 24,
                        "Resource: Room-Late (Conference Room) | User: UserB | Hours: 23:00-24:00")
        );
    }

    /**
     * Verifies {@link Reservation#getDetails()} formatting with domain boundary hours and empty string fields.
     *
     * @param resourceId   Resource identifier.
     * @param resourceType Resource category.
     * @param user         User name.
     * @param startHour    Reservation start hour.
     * @param endHour      Reservation end hour.
     * @param expected     Expected formatted details string.
     */
    @ParameterizedTest
    @MethodSource("boundaryReservationsProvider")
    public void testGetDetailsBoundaryValues(
            String resourceId,
            ResourceType resourceType,
            String user,
            int startHour,
            int endHour,
            String expected) {

        Reservation res = new Reservation(resourceId, resourceType, user, startHour, endHour);
        assertEquals(expected, res.getDetails(), "Formatted details for boundary reservation should match expected output.");
    }

    /**
     * Verifies {@link NullPointerException} when {@link Reservation#getDetails()} is called
     * on a reservation whose {@link ResourceType} is {@code null}.
     *
     * @param resourceId Resource identifier.
     * @param user       User name.
     * @param startHour  Reservation start hour.
     * @param endHour    Reservation end hour.
     */
    @ParameterizedTest
    @CsvSource(textBlock = """
            Room-101, Jan, 9, 11
            Desk-02, Anna, 0, 24
            """)
    public void testGetDetailsNullResourceTypeThrowsNPE(
            String resourceId,
            String user,
            int startHour,
            int endHour) {

        Reservation res = new Reservation(resourceId, null, user, startHour, endHour);
        assertThrows(
                NullPointerException.class,
                res::getDetails,
                "Calling getDetails() with a null ResourceType must throw NullPointerException.");
    }
}
