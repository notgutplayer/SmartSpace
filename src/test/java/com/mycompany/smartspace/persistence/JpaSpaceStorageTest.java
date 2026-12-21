package com.mycompany.smartspace.persistence;

import com.mycompany.smartspace.model.ResourceType;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Parameterized JPA persistence tests verifying table schema generation, one-to-many relation
 * persistence, and JPQL read operations against an in-memory Apache Derby database.
 *
 * @author Paweł Kłosek
 * @version 6.0
 */
public class JpaSpaceStorageTest {

    /** Storage instance backed by an isolated in-memory Apache Derby database per test run. */
    private JpaSpaceStorage storage;

    /**
     * Constructs JpaSpaceStorageTest.
     */
    public JpaSpaceStorageTest() {}

    /**
     * Initializes an isolated in-memory Derby database and generates tables via EclipseLink before each test.
     */
    @BeforeEach
    public void setUp() {
        String dbName = "smartspace_test_" + UUID.randomUUID().toString().replace("-", "");
        Map<String, Object> overrides = Map.of(
                "jakarta.persistence.jdbc.driver", "org.apache.derby.jdbc.EmbeddedDriver",
                "jakarta.persistence.jdbc.url", "jdbc:derby:memory:" + dbName + ";create=true",
                "jakarta.persistence.jdbc.user", "app",
                "jakarta.persistence.jdbc.password", "app",
                "jakarta.persistence.schema-generation.database.action", "drop-and-create",
                "eclipselink.logging.level", "SEVERE");
        storage = new JpaSpaceStorage(overrides);
    }

    /**
     * Closes the JPA entity manager factory after each test execution.
     */
    @AfterEach
    public void tearDown() {
        if (storage != null) {
            storage.close();
        }
    }

    /**
     * Verifies persisting a resource and a linked reservation across the two related tables,
     * and reading them back via JPQL queries.
     *
     * @param resourceCode Resource business identifier.
     * @param resourceType Category of the resource.
     * @param userName     Name of the booking user.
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
    public void testSaveAndReadResourceWithReservation(
            String resourceCode,
            ResourceType resourceType,
            String userName,
            int startHour,
            int endHour) {

        SpaceResourceEntity resource = new SpaceResourceEntity(resourceCode, resourceType);
        storage.saveResource(resource);
        assertNotNull(resource.getId(), "Persisted SpaceResourceEntity should receive a generated ID.");

        ReservationEntity reservation = new ReservationEntity(userName, startHour, endHour, resource);
        storage.saveReservation(reservation);
        assertNotNull(reservation.getId(), "Persisted ReservationEntity should receive a generated ID.");

        List<SpaceResourceEntity> resources = storage.findAllResources();
        assertEquals(1, resources.size(), "Database should contain exactly one persisted resource.");
        assertEquals(resourceCode, resources.get(0).getResourceCode(), "Read resource code should match saved value.");
        assertEquals(resourceType, resources.get(0).getResourceType(), "Read resource type should match saved value.");

        List<ReservationEntity> reservations = storage.findAllReservations();
        assertEquals(1, reservations.size(), "Database should contain exactly one persisted reservation.");
        ReservationEntity loaded = reservations.get(0);
        assertEquals(userName, loaded.getUserName(), "Read user name should match saved value.");
        assertEquals(startHour, loaded.getStartHour(), "Read start hour should match saved value.");
        assertEquals(endHour, loaded.getEndHour(), "Read end hour should match saved value.");
        assertEquals(resourceCode, loaded.getResource().getResourceCode(),
                "Reservation foreign key relation should resolve to the linked resource.");

        List<ReservationEntity> byType = storage.findReservationsByResourceType(resourceType);
        assertEquals(1, byType.size(), "JPQL filter by resource category should return the saved reservation.");
    }
}
