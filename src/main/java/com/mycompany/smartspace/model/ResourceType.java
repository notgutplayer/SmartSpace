package com.mycompany.smartspace.model;

/**
 * Enumeration representing available categories of reservable resources in SmartSpace.
 *
 * @author Paweł Kłosek
 * @version 3.1
 */
public enum ResourceType {
    /** Conference or meeting room. */
    ROOM("Conference Room"),
    /** Individual workstation or hot desk. */
    DESK("Workstation / Desk"),
    /** Shared hardware such as projector or test bench. */
    EQUIPMENT("Shared Equipment"),
    /** Other unclassified space or resource. */
    OTHER("Other Resource");

    /** Human-readable label displayed in the user interface. */
    private final String displayName;

    /**
     * Constructs a ResourceType constant with a readable label.
     *
     * @param displayName Readable category name.
     */
    ResourceType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the human-readable name of the resource category.
     *
     * @return Display name string.
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the display name of this resource category.
     *
     * @return Display name string.
     */
    @Override
    public String toString() {
        return displayName;
    }
}