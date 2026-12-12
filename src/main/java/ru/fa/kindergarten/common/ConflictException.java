package ru.fa.kindergarten.common;

/** Signals that an operation conflicts with the current domain state. */
public class ConflictException extends RuntimeException {
    /**
     * Creates an exception with a user-safe explanation.
     * @param message human-readable error detail
     */
    public ConflictException(String message) {
        super(message);
    }
}
