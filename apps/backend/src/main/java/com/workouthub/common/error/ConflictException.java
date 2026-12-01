package com.workouthub.common.error;

/** The request clashes with the current state of a resource (duplicate key, id in use...). Maps to HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
