package com.mycompany.smartspace.model;

/**
 * Custom checked exception thrown when a reservation conflict or invalid data occurs.
 *
 * @author Paweł Kłosek
 * @version 4.0
 */
public class SmartSpaceException extends Exception {

    /**
     * Constructs a new exception with the specified detail message.
     *
     * @param message Detailed error description.
     */
    public SmartSpaceException(String message) {
        super(message);
    }
}
