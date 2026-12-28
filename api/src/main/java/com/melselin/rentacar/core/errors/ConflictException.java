package com.melselin.rentacar.core.errors;

/** The request is fine, but it clashes with what is already there: 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
