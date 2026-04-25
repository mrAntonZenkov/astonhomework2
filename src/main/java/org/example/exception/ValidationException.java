package org.example.exception;

public class ValidationException extends RuntimeException {
    public ValidationException(String msg) {
        super("Валидация: " + msg);
    }
}
