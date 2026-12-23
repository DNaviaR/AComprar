package com.acomprar.common;

/** Se lanza cuando la operación choca con el estado actual (duplicados, recursos en uso). Se traduce a HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
