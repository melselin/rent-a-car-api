package com.melselin.rentacar.core.errors;

/** The values make no sense together: 400. */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
