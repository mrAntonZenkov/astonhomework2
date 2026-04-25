package org.example.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    public static String handle(Exception e) {
        return switch (e) {
            case ValidationException ex -> { log.warn("Validation failed: {}", ex.getMessage()); yield " " + ex.getMessage(); }
            case UserNotFoundException ex -> { log.warn("Entity not found: {}", ex.getMessage()); yield " " + ex.getMessage(); }
            case DatabaseException ex -> { log.error("DB Error", ex); yield "Ошибка базы данных. Операция отменена."; }
            default -> { log.error("Unexpected Error", e); yield "Внутренняя ошибка приложения."; }
        };
    }
}
