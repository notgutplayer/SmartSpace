package com.mycompany.smartspace.model;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SpaceManager} covering valid, invalid (exception-throwing),
 * and boundary cases for all public business methods.
 *
 * @author Paweł Kłosek
 * @version 4.0
 */
public class SpaceManagerTest {

    /** Tested SpaceManager instance reinitialized before each test. */
    private SpaceManager manager;

    /**
     * Initializes a fresh SpaceManager instance before every test case.
     */
    @BeforeEach
    public void setUp() {
        manager = new SpaceManager();
    }

    // =========================================================================
    // addReservation() - SYTUACJE POPRAWNE
    // =========================================================================

    /**
     * Verifies adding a standard valid reservation.
     */
    @Test
    public void testAddReservationValid() {
        assertDoesNotThrow(() ->
                manager.addReservation("Room-101", ResourceType.ROOM, "JanKowalski", 9, 11));

        List<Reservation> result = manager.getReservations();
        assertEquals(1, result.size());
        assertEquals("Room-101", result.get(0).resourceId());
        assertEquals(ResourceType.ROOM, result.get(0).resourceType());
        assertEquals("JanKowalski", result.get(0).user());
        assertEquals(9, result.get(0).startHour());
        assertEquals(11, result.get(0).endHour());
    }

    /**
     * Verifies adding multiple non-overlapping reservations for the same and different resources.
     */
    @Test
    public void testAddMultipleValidReservations() {
        assertDoesNotThrow(() -> {
            manager.addReservation("Room-101", ResourceType.ROOM, "Anna", 8, 10);
            manager.addReservation("Room-101", ResourceType.ROOM, "Piotr", 14, 16);
            manager.addReservation("Desk-05", ResourceType.DESK, "Marek", 8, 10);
        });

        assertEquals(3, manager.getReservations().size());
    }

    // =========================================================================
    // addReservation() - SYTUACJE GRANICZNE
    // =========================================================================

    /**
     * Verifies boundary hours: full day (0-24) and minimal 1-hour slots (0-1, 23-24).
     */
    @Test
    public void testAddReservationBoundaryHours() {
        assertDoesNotThrow(() -> {
            manager.addReservation("Room-FullDay", ResourceType.ROOM, "UserA", 0, 24);
            manager.addReservation("Desk-Early", ResourceType.DESK, "UserB", 0, 1);
            manager.addReservation("Desk-Late", ResourceType.DESK, "UserC", 23, 24);
        });

        assertEquals(3, manager.getReservations().size());
    }

    /**
     * Verifies adjacent (touching) reservations on the same resource do not conflict
     * (endHour of one equals startHour of the next).
     */
    @Test
    public void testAddReservationTouchingIntervalsAllowed() {
        assertDoesNotThrow(() -> {
            manager.addReservation("Room-101", ResourceType.ROOM, "User1", 10, 12);
            manager.addReservation("Room-101", ResourceType.ROOM, "User2", 12, 14);
            manager.addReservation("Room-101", ResourceType.ROOM, "User3", 8, 10);
        });

        assertEquals(3, manager.getReservations().size());
    }

    /**
     * Verifies leading/trailing whitespace is trimmed before storing and conflict checking.
     */
    @Test
    public void testAddReservationTrimsWhitespace() {
        assertDoesNotThrow(() ->
                manager.addReservation("  Room-101  ", ResourceType.ROOM, "  Jan  ", 9, 10));

        Reservation stored = manager.getReservations().get(0);
        assertEquals("Room-101", stored.resourceId());
        assertEquals("Jan", stored.user());
    }

    // =========================================================================
    // addReservation() - SYTUACJE NIEPOPRAWNE (WYJĄTKI)
    // =========================================================================

    /**
     * Verifies NullPointerException thrown by Lombok @NonNull for null arguments.
     */
    @Test
    public void testAddReservationNullArgumentsThrowNPE() {
        assertThrows(NullPointerException.class, () ->
                manager.addReservation(null, ResourceType.ROOM, "Jan", 9, 11));
        assertThrows(NullPointerException.class, () ->
                manager.addReservation("Room-101", null, "Jan", 9, 11));
        assertThrows(NullPointerException.class, () ->
                manager.addReservation("Room-101", ResourceType.ROOM, null, 9, 11));
    }

    /**
     * Verifies SmartSpaceException when resource ID or user name is empty or whitespace-only.
     */
    @Test
    public void testAddReservationEmptyOrBlankStringsThrowException() {
        assertThrows(SmartSpaceException.class, () ->
                manager.addReservation("", ResourceType.ROOM, "Jan", 9, 11));
        assertThrows(SmartSpaceException.class, () ->
                manager.addReservation("   ", ResourceType.ROOM, "Jan", 9, 11));
        assertThrows(SmartSpaceException.class, () ->
                manager.addReservation("Room-101", ResourceType.ROOM, "", 9, 11));
        assertThrows(SmartSpaceException.class, () ->
                manager.addReservation("Room-101", ResourceType.ROOM, "   ", 9, 11));
    }

    /**
     * Verifies SmartSpaceException for invalid and out-of-range hour boundaries.
     */
    @Test
    public void testAddReservationInvalidHoursThrowException() {
        assertThrows(SmartSpaceException.class, () ->
                manager.addReservation("Room-101", ResourceType.ROOM, "Jan", -1, 10));
        assertThrows(SmartSpaceException.class, () ->
                manager.addReservation("Room-101", ResourceType.ROOM, "Jan", 10, 25));
        assertThrows(SmartSpaceException.class, () ->
                manager.addReservation("Room-101", ResourceType.ROOM, "Jan", 10, 10));
        assertThrows(SmartSpaceException.class, () ->
                manager.addReservation("Room-101", ResourceType.ROOM, "Jan", 14, 12));
    }

    /**
     * Verifies SmartSpaceException on overlapping intervals (including case-insensitive resource ID).
     */
    @Test
    public void testAddReservationTimeConflictThrowsException() throws SmartSpaceException {
        manager.addReservation("Room-101", ResourceType.ROOM, "Jan", 10, 14);

        assertThrows(SmartSpaceException.class, () ->
                manager.addReservation("Room-101", ResourceType.ROOM, "Anna", 13, 15));
        assertThrows(SmartSpaceException.class, () ->
                manager.addReservation("room-101", ResourceType.ROOM, "Piotr", 9, 11));
        assertThrows(SmartSpaceException.class, () ->
                manager.addReservation("ROOM-101", ResourceType.ROOM, "Ewa", 11, 12));
    }

    // =========================================================================
    // filterReservations() - SYTUACJE POPRAWNE, GRANICZNE I NIEPOPRAWNE
    // =========================================================================

    /**
     * Verifies filtering by resource name substring, by ResourceType, and by both combined.
     */
    @Test
    public void testFilterReservationsValidCriteria() throws SmartSpaceException {
        manager.addReservation("Room-101", ResourceType.ROOM, "Jan", 9, 10);
        manager.addReservation("Room-202", ResourceType.ROOM, "Anna", 10, 12);
        manager.addReservation("Desk-101", ResourceType.DESK, "Piotr", 8, 16);

        assertEquals(2, manager.filterReservations("Room", null).size());
        assertEquals(1, manager.filterReservations(null, ResourceType.DESK).size());
        assertEquals(1, manager.filterReservations("101", ResourceType.ROOM).size());
    }

    /**
     * Verifies boundary cases: empty manager, null/blank filters, case-insensitivity, and no matches.
     */
    @Test
    public void testFilterReservationsBoundaryCases() throws SmartSpaceException {
        assertTrue(manager.filterReservations("Room", ResourceType.ROOM).isEmpty());

        manager.addReservation("Projector-HD", ResourceType.EQUIPMENT, "Jan", 12, 14);

        assertEquals(1, manager.filterReservations(null, null).size());
        assertEquals(1, manager.filterReservations("   ", null).size());

        assertEquals(1, manager.filterReservations("projector", ResourceType.EQUIPMENT).size());

        assertTrue(manager.filterReservations("NonExistent", null).isEmpty());
    }

    /**
     * Verifies that the list returned by filterReservations() is unmodifiable and throws
     * UnsupportedOperationException on modification attempts.
     */
    @Test
    public void testFilterReservationsReturnsUnmodifiableList() throws SmartSpaceException {
        manager.addReservation("Room-101", ResourceType.ROOM, "Jan", 9, 11);
        List<Reservation> filtered = manager.filterReservations("Room", null);

        Reservation extra = new Reservation("Room-999", ResourceType.ROOM, "Test", 12, 13);
        assertThrows(UnsupportedOperationException.class, () -> filtered.add(extra));
    }
}