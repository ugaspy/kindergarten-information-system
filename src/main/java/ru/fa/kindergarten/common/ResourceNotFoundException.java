package ru.fa.kindergarten.common;

/** Signals that a requested domain object does not exist. */
public class ResourceNotFoundException extends RuntimeException {
    /**
     * Creates an exception with a message suitable for the user interface.
     * @param message human-readable error detail
     */
    public ResourceNotFoundException(String message) { super(message); }
}

