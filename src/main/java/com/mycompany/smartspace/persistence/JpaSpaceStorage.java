package com.mycompany.smartspace.persistence;

import com.mycompany.smartspace.model.ResourceType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.List;
import java.util.Map;
import lombok.NonNull;
import lombok.extern.java.Log;

/**
 * Prototype JPA data access layer performing write and read operations on the
 * {@code SPACE_RESOURCE} and {@code SPACE_RESERVATION} tables using {@code RESOURCE_LOCAL}
 * transactions and JPQL queries.
 *
 * @author Paweł Kłosek
 * @version 6.0
 */
@Log
public class JpaSpaceStorage implements AutoCloseable {

    /** Name of the persistence unit defined in {@code META-INF/persistence.xml}. */
    public static final String PERSISTENCE_UNIT_NAME = "SmartSpacePU";

    /** JPA entity manager factory for creating short-lived entity managers. */
    private final EntityManagerFactory entityManagerFactory;

    /**
     * Constructs a new {@code JpaSpaceStorage} using the default {@code SmartSpacePU} configuration.
     */
    public JpaSpaceStorage() {
        this.entityManagerFactory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
        log.info("Initialized EntityManagerFactory for persistence unit: " + PERSISTENCE_UNIT_NAME);
    }

    /**
     * Constructs a new {@code JpaSpaceStorage} with custom JPA property overrides.
     *
     * @param overrides Map of JPA configuration properties overriding {@code persistence.xml}.
     */
    public JpaSpaceStorage(@NonNull Map<String, Object> overrides) {
        this.entityManagerFactory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME, overrides);
        log.info("Initialized EntityManagerFactory with custom overrides for: " + PERSISTENCE_UNIT_NAME);
    }

    /**
     * Persists a {@link SpaceResourceEntity} (and any cascaded reservations) into the database.
     *
     * @param resource Resource entity to persist.
     */
    public void saveResource(@NonNull SpaceResourceEntity resource) {
        try (EntityManager em = entityManagerFactory.createEntityManager()) {
            em.getTransaction().begin();
            em.persist(resource);
            em.getTransaction().commit();
            log.info("Persisted SpaceResourceEntity: " + resource.getResourceCode());
        }
    }

    /**
     * Persists a {@link ReservationEntity} referencing an existing {@link SpaceResourceEntity}.
     *
     * @param reservation Reservation entity to persist.
     */
    public void saveReservation(@NonNull ReservationEntity reservation) {
        try (EntityManager em = entityManagerFactory.createEntityManager()) {
            em.getTransaction().begin();
            SpaceResourceEntity managedResource = em.find(
                    SpaceResourceEntity.class,
                    reservation.getResource().getId());
            reservation.setResource(managedResource);
            em.persist(reservation);
            em.getTransaction().commit();
            log.info("Persisted ReservationEntity for user: " + reservation.getUserName());
        }
    }

    /**
     * Retrieves all resources stored in the {@code SPACE_RESOURCE} table using JPQL.
     *
     * @return List of all persisted {@link SpaceResourceEntity} records.
     */
    public List<SpaceResourceEntity> findAllResources() {
        try (EntityManager em = entityManagerFactory.createEntityManager()) {
            return em.createQuery(
                            "SELECT r FROM SpaceResourceEntity r ORDER BY r.resourceCode",
                            SpaceResourceEntity.class)
                    .getResultList();
        }
    }

    /**
     * Retrieves all reservations together with their associated resources using a JPQL join fetch.
     *
     * @return List of all persisted {@link ReservationEntity} records.
     */
    public List<ReservationEntity> findAllReservations() {
        try (EntityManager em = entityManagerFactory.createEntityManager()) {
            return em.createQuery(
                            "SELECT res FROM ReservationEntity res JOIN FETCH res.resource ORDER BY res.startHour",
                            ReservationEntity.class)
                    .getResultList();
        }
    }

    /**
     * Retrieves reservations filtered by their parent resource category using JPQL.
     *
     * @param resourceType Category of the reserved resource.
     * @return List of matching {@link ReservationEntity} records.
     */
    public List<ReservationEntity> findReservationsByResourceType(@NonNull ResourceType resourceType) {
        try (EntityManager em = entityManagerFactory.createEntityManager()) {
            return em.createQuery(
                            "SELECT res FROM ReservationEntity res JOIN FETCH res.resource "
                                    + "WHERE res.resource.resourceType = :type ORDER BY res.startHour",
                            ReservationEntity.class)
                    .setParameter("type", resourceType)
                    .getResultList();
        }
    }

    /**
     * Closes the underlying {@link EntityManagerFactory} when storage is no longer needed.
     */
    @Override
    public void close() {
        if (entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
            log.info("Closed EntityManagerFactory for persistence unit: " + PERSISTENCE_UNIT_NAME);
        }
    }
}
