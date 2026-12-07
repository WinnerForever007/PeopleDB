package com.example.peopledb.exception;

public class UnableToSaveException extends RuntimeException {
    public UnableToSaveException(String message) {
        super(message);
    }

    public UnableToSaveException(String message, Throwable cause) {
        super(message, cause);
    }
}
