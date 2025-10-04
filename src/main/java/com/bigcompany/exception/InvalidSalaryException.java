package com.bigcompany.exception;

public class InvalidSalaryException extends RuntimeException {
    public InvalidSalaryException(String message, Throwable cause) {
        super(message, cause);
    }
}
