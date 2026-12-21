package com.mycompany.smartspace.model;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Parameterized unit tests for {@link SpaceManager} covering valid,
 * domain-boundary, and exception-throwing cases for all public business methods.
 *
 * @author Paweł Kłosek
 * @version 5.1
 */
public class SpaceManagerTest {

    /** Fresh SpaceManager instance initialized before each test execution. */
    private SpaceManager manager;

    /**
     * Constructs SpaceManagerTest.
     */
    public SpaceManagerTest() {}

    /**
     * Initializes a fresh {@link SpaceManager} instance before each parameterized test invocation.
     */
    @BeforeEach
    public void setUp() {
        manager = new SpaceManager();
    }

    /**
     * Verifies adding valid reservations across all resource categories and checks stored field values.
     *
     * @param resourceId   Resource identifier.
     * @param resourceType Resource category.
     * @param user         User name.
     * @param startHour    Reservation start hour.
     * @param endHour      Reservation end hour.
     */
    @ParameterizedTest
    @CsvSource(textBlock = """
            Room-101, ROOM, JanKowalski, 9, 11
            Desk-05, DESK, AnnaNowak, 8, 16
            Projector-HD, EQUIPMENT, PiotrZielinski, 13, 15
            Parking-A1, OTHER, MarekKowal, 7, 18
            """)
    public void testAddReservationValid(
            String resourceId,
            ResourceType resourceType,
            String user,
            int startHour,
            int endHour) {

        assertDoesNotThrow(
                () -> manager.addReservation(resourceId, resourceType, user, startHour, endHour),
                "Valid reservation should be added without throwing an exception.");

        List<Reservation> result = manager.getReservations();
        assertEquals(1, result.size(), "Manager should contain exactly one reservation after adding a valid entry.");
        Reservation stored = result.get(0);
        assertEquals(resourceId, stored.resourceId(), "Stored resource ID should match the input value.");
        assertEquals(resourceType, stored.resourceType(), "Stored resource type should match the input value.");
        assertEquals(user, stored.user(), "Stored user name should match the input value.");
        assertEquals(startHour, stored.startHour(), "Stored start hour should match the input value.");
        assertEquals(endHour, stored.endHour(), "Stored end hour should match the input value.");
    }

    /**
     * Verifies domain boundary hours: full day (0-24) and minimal 1-hour slots at day edges (0-1, 23-24).
     *
     * @param resourceId   Resource identifier.
     * @param resourceType Resource category.
     * @param user         User name.
     * @param startHour    Boundary start hour.
     * @param endHour      Boundary end hour.
     */
    @ParameterizedTest
    @CsvSource(textBlock = """
            Room-FullDay, ROOM, UserA, 0, 24
            Desk-Early, DESK, UserB, 0, 1
            Desk-Late, DESK, UserC, 23, 24
            """)
    public void testAddReservationBoundaryHours(
            String resourceId,
            ResourceType resourceType,
            String user,
            int startHour,
            int endHour) {

        assertDoesNotThrow(
                () -> manager.addReservation(resourceId, resourceType, user, startHour, endHour),
                "Reservation with valid domain boundary hours should be accepted.");

        List<Reservation> result = manager.getReservations();
        assertEquals(1, result.size(), "Manager should store the boundary-hour reservation.");
        assertEquals(startHour, result.get(0).startHour(), "Stored start hour should match boundary value.");
        assertEquals(endHour, result.get(0).endHour(), "Stored end hour should match boundary value.");
    }

    /**
     * Verifies adjacent (touching) intervals on the same resource and identical intervals
     * on different resources do not conflict.
     *
     * @param resourceId   Resource identifier.
     * @param resourceType Resource category.
     * @param user         User name.
     * @param startHour    Reservation start hour.
     * @param endHour      Reservation end hour.
     * @throws SmartSpaceException When seeding the baseline reservation unexpectedly fails.
     */
    @ParameterizedTest
    @CsvSource(textBlock = """
            Room-101, ROOM, UserBefore, 8, 10
            Room-101, ROOM, UserAfter, 12, 14
            Desk-01, DESK, UserOtherResource, 10, 12
            """)
    public void testAddReservationNonConflictingIntervals(
            String resourceId,
            ResourceType resourceType,
            String user,
            int startHour,
            int endHour) throws SmartSpaceException {

        manager.addReservation("Room-101", ResourceType.ROOM, "BaseUser", 10, 12);

        assertDoesNotThrow(
                () -> manager.addReservation(resourceId, resourceType, user, startHour, endHour),
                "Adjacent or different-resource reservations must not trigger a conflict.");

        assertEquals(2, manager.getReservations().size(), "Manager should contain both non-conflicting reservations.");
    }

    /**
     * Supplies resource IDs and user names padded with leading/trailing spaces or tabs
     * along with expected trimmed values.
     *
     * @return Stream of test arguments for whitespace trimming verification.
     */
    private static Stream<Arguments> whitespaceInputsProvider() {
        return Stream.of(
                Arguments.of("  Room-101  ", "  Jan  ", "Room-101", "Jan"),
                Arguments.of("\tDesk-02\t", " Anna ", "Desk-02", "Anna")
        );
    }

    /**
     * Verifies leading and trailing whitespace is trimmed from resource ID and user name before storing.
     *
     * @param rawResourceId      Untrimmed resource identifier.
     * @param rawUser            Untrimmed user name.
     * @param expectedResourceId Expected trimmed resource identifier.
     * @param expectedUser       Expected trimmed user name.
     */
    @ParameterizedTest
    @MethodSource("whitespaceInputsProvider")
    public void testAddReservationTrimsWhitespace(
            String rawResourceId,
            String rawUser,
            String expectedResourceId,
            String expectedUser) {

        assertDoesNotThrow(
                () -> manager.addReservation(rawResourceId, ResourceType.ROOM, rawUser, 9, 10),
                "Reservation with surrounding whitespace should be trimmed and accepted.");

        Reservation stored = manager.getReservations().get(0);
        assertEquals(expectedResourceId, stored.resourceId(), "Resource ID should be trimmed of surrounding whitespace.");
        assertEquals(expectedUser, stored.user(), "User name should be trimmed of surrounding whitespace.");
    }

    /**
     * Supplies combinations where one required {@code @NonNull} argument
     * ({@code resourceId}, {@code resourceType}, or {@code user}) is {@code null}.
     *
     * @return Stream of test arguments containing null values.
     */
    private static Stream<Arguments> nullArgumentsProvider() {
        return Stream.of(
                Arguments.of(null, ResourceType.ROOM, "Jan"),
                Arguments.of("Room-101", null, "Jan"),
                Arguments.of("Room-101", ResourceType.ROOM, null)
        );
    }

    /**
     * Verifies Lombok {@code @NonNull} throws {@link NullPointerException}
     * when any required reference argument is {@code null}.
     *
     * @param resourceId   Resource identifier (may be {@code null}).
     * @param resourceType Resource category (may be {@code null}).
     * @param user         User name (may be {@code null}).
     */
    @ParameterizedTest
    @MethodSource("nullArgumentsProvider")
    public void testAddReservationNullArgumentsThrowNPE(
            String resourceId,
            ResourceType resourceType,
            String user) {

        assertThrows(
                NullPointerException.class,
                () -> manager.addReservation(resourceId, resourceType, user, 9, 11),
                "Passing null for a @NonNull parameter must throw NullPointerException.");
    }

    /**
     * Supplies empty or whitespace-only strings for {@code resourceId} or {@code user}.
     *
     * @return Stream of test arguments containing blank strings.
     */
    private static Stream<Arguments> blankStringsProvider() {
        return Stream.of(
                Arguments.of("", "Jan"),
                Arguments.of("   ", "Jan"),
                Arguments.of("Room-101", ""),
                Arguments.of("Room-101", "   ")
        );
    }

    /**
     * Verifies {@link SmartSpaceException} is thrown when resource ID or user name
     * is empty or contains only whitespace.
     *
     * @param resourceId Resource identifier.
     * @param user       User name.
     */
    @ParameterizedTest
    @MethodSource("blankStringsProvider")
    public void testAddReservationBlankStringsThrowException(String resourceId, String user) {
        assertThrows(
                SmartSpaceException.class,
                () -> manager.addReservation(resourceId, ResourceType.ROOM, user, 9, 11),
                "Empty or blank resource ID or user name must throw SmartSpaceException.");
    }

    /**
     * Verifies {@link SmartSpaceException} for domain-invalid hour ranges
     * (below 0, above 24, zero-length, or reversed).
     *
     * @param startHour Invalid start hour.
     * @param endHour   Invalid end hour.
     */
    @ParameterizedTest
    @CsvSource(textBlock = """
            -1, 10
            10, 25
            10, 10
            14, 12
            0, 0
            24, 24
            """)
    public void testAddReservationInvalidHoursThrowException(int startHour, int endHour) {
        assertThrows(
                SmartSpaceException.class,
                () -> manager.addReservation("Room-101", ResourceType.ROOM, "Jan", startHour, endHour),
                "Invalid hour range (" + startHour + "-" + endHour + ") must throw SmartSpaceException.");
    }

    /**
     * Verifies {@link SmartSpaceException} when a new reservation overlaps an existing one (10-14),
     * including case-insensitive resource IDs.
     *
     * @param conflictingResourceId Conflicting resource identifier.
     * @param startHour             Overlapping start hour.
     * @param endHour               Overlapping end hour.
     * @throws SmartSpaceException When seeding the baseline reservation unexpectedly fails.
     */
    @ParameterizedTest
    @CsvSource(textBlock = """
            Room-101, 13, 15
            room-101, 9, 11
            ROOM-101, 11, 12
            Room-101, 8, 16
            Room-101, 10, 14
            """)
    public void testAddReservationTimeConflictThrowsException(
            String conflictingResourceId,
            int startHour,
            int endHour) throws SmartSpaceException {

        manager.addReservation("Room-101", ResourceType.ROOM, "Jan", 10, 14);

        assertThrows(
                SmartSpaceException.class,
                () -> manager.addReservation(conflictingResourceId, ResourceType.ROOM, "Anna", startHour, endHour),
                "Overlapping reservation for " + conflictingResourceId + " (" + startHour + "-" + endHour + ") must throw SmartSpaceException.");
    }

    /**
     * Supplies query string, {@link ResourceType} filter, and expected match count against 3 seeded reservations.
     *
     * @return Stream of filter criteria test arguments.
     */
    private static Stream<Arguments> filterCriteriaProvider() {
        return Stream.of(
                Arguments.of("Room", null, 2),
                Arguments.of(null, ResourceType.DESK, 1),
                Arguments.of("101", ResourceType.ROOM, 1),
                Arguments.of(null, null, 3),
                Arguments.of("   ", null, 3),
                Arguments.of("room", ResourceType.ROOM, 2),
                Arguments.of("NonExistent", null, 0)
        );
    }

    /**
     * Verifies stream-based filtering by substring, resource type, combined criteria,
     * blank/null inputs, and case-insensitivity.
     *
     * @param query         Optional resource ID substring filter.
     * @param typeFilter    Optional resource category filter.
     * @param expectedCount Expected number of matching reservations.
     * @throws SmartSpaceException When seeding test reservations unexpectedly fails.
     */
    @ParameterizedTest
    @MethodSource("filterCriteriaProvider")
    public void testFilterReservations(String query, ResourceType typeFilter, int expectedCount) throws SmartSpaceException {
        manager.addReservation("Room-101", ResourceType.ROOM, "Jan", 9, 10);
        manager.addReservation("Room-202", ResourceType.ROOM, "Anna", 10, 12);
        manager.addReservation("Desk-101", ResourceType.DESK, "Piotr", 8, 16);

        List<Reservation> filtered = manager.filterReservations(query, typeFilter);
        assertEquals(
                expectedCount,
                filtered.size(),
                "Filter (query='" + query + "', type=" + typeFilter + ") should return " + expectedCount + " reservation(s).");
    }

    /**
     * Supplies filter criteria combinations tested against an empty {@link SpaceManager}.
     *
     * @return Stream of filter criteria test arguments for an empty manager.
     */
    private static Stream<Arguments> emptyManagerFilterProvider() {
        return Stream.of(
                Arguments.of(null, null),
                Arguments.of("Room", null),
                Arguments.of(null, ResourceType.ROOM),
                Arguments.of("Room", ResourceType.ROOM)
        );
    }

    /**
     * Verifies filtering an empty manager always returns an empty list regardless of filter criteria.
     *
     * @param query      Optional resource ID substring filter.
     * @param typeFilter Optional resource category filter.
     */
    @ParameterizedTest
    @MethodSource("emptyManagerFilterProvider")
    public void testFilterReservationsOnEmptyManager(String query, ResourceType typeFilter) {
        assertTrue(
                manager.filterReservations(query, typeFilter).isEmpty(),
                "Filtering an empty SpaceManager must return an empty list.");
    }

    /**
     * Supplies filter criteria used to verify that the returned list is unmodifiable.
     *
     * @return Stream of filter criteria test arguments for unmodifiability checks.
     */
    private static Stream<Arguments> unmodifiableFilterProvider() {
        return Stream.of(
                Arguments.of("Room", null),
                Arguments.of(null, ResourceType.DESK),
                Arguments.of(null, null)
        );
    }

    /**
     * Verifies that the list returned by {@link SpaceManager#filterReservations(String, ResourceType)}
     * rejects structural modifications with {@link UnsupportedOperationException}.
     *
     * @param query      Optional resource ID substring filter.
     * @param typeFilter Optional resource category filter.
     * @throws SmartSpaceException When seeding test reservations unexpectedly fails.
     */
    @ParameterizedTest
    @MethodSource("unmodifiableFilterProvider")
    public void testFilterReservationsReturnsUnmodifiableList(String query, ResourceType typeFilter) throws SmartSpaceException {
        manager.addReservation("Room-101", ResourceType.ROOM, "Jan", 9, 11);
        manager.addReservation("Desk-01", ResourceType.DESK, "Anna", 12, 14);
        List<Reservation> filtered = manager.filterReservations(query, typeFilter);

        Reservation extra = new Reservation("Room-999", ResourceType.ROOM, "Test", 15, 16);
        assertThrows(
                UnsupportedOperationException.class,
                () -> filtered.add(extra),
                "List returned by filterReservations() must be unmodifiable.");
    }
}
