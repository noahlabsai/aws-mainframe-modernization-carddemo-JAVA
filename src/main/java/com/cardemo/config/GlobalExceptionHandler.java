package com.cardemo.config;

import com.cardemo.common.CardDemoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Global exception handler - replaces COBOL ABEND handling.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CardDemoException.class)
    public ResponseEntity<Map<String, String>> handleCardDemoException(
            CardDemoException ex) {
        log.error("CardDemo error: {}", ex.getMessage());
        HttpStatus status = switch (ex.getAbendData().getAbendCode()) {
            case "NFND" -> HttpStatus.NOT_FOUND;
            case "DUPL" -> HttpStatus.CONFLICT;
            case "INVT", "INVC" -> HttpStatus.BAD_REQUEST;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
        return ResponseEntity.status(status).body(Map.of(
                "error", ex.getAbendData().getAbendCode(),
                "program", ex.getAbendData().getAbendCulprit(),
                "message", ex.getAbendData().getAbendReason()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneral(Exception ex) {
        log.error("Unexpected error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "9999", "message", "Internal error"));
    }
}
