package com.bigcompany.exception;

public class NotSufficientDataException extends RuntimeException {
    public NotSufficientDataException(String message) {
        super(message);
    }
}
