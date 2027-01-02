package com.ruleengine.api;

import com.ruleengine.engine.RuleNotFoundException;
import com.ruleengine.engine.PreFilterException;
import com.ruleengine.engine.RuleValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuleValidationException.class)
    public ResponseEntity<Map<String, Object>> invalidRule(RuleValidationException ex) {
        return body(HttpStatus.BAD_REQUEST, "Invalid rule definition", ex.getErrors());
    }

    // @clause:ASHOK-2701:REQ-004 reports invalid pre-filter configuration as a client error.
    /** Converts pre-filter failures into HTTP 400 responses. */
    // @property-none: This fixed exception-to-response adapter is covered by API examples, not a generated input property.
    @ExceptionHandler(PreFilterException.class)
    public ResponseEntity<Map<String, Object>> invalidPreFilter(PreFilterException ex) {
        return body(HttpStatus.BAD_REQUEST, "Invalid pre-filter configuration", List.of(ex.getMessage()));
    }

    @ExceptionHandler(RuleNotFoundException.class)
    public ResponseEntity<Map<String, Object>> notFound(RuleNotFoundException ex) {
        return body(HttpStatus.NOT_FOUND, ex.getMessage(), List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> badRequest(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage()).toList();
        return body(HttpStatus.BAD_REQUEST, "Request validation failed", errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> unreadable(HttpMessageNotReadableException ex) {
        String msg = ex.getMostSpecificCause().getMessage();
        return body(HttpStatus.BAD_REQUEST, "Malformed JSON request", List.of(String.valueOf(msg)));
    }

    private ResponseEntity<Map<String, Object>> body(HttpStatus status, String message, List<String> errors) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("timestamp", Instant.now().toString());
        m.put("status", status.value());
        m.put("message", message);
        m.put("errors", errors);
        return ResponseEntity.status(status).body(m);
    }
}
