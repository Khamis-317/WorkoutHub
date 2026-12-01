package com.workouthub.common.error;

/**
 * The request is well-formed but semantically wrong (e.g. it references an exercise that
 * does not exist). Bean Validation handles shape errors; this covers rules that need data.
 * Maps to HTTP 422.
 */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
