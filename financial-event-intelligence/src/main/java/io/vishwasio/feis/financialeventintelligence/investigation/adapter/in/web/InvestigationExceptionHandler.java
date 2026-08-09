package io.vishwasio.feis.financialeventintelligence.investigation.adapter.in.web;

import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class InvestigationExceptionHandler {

    @ExceptionHandler(InvestigationNotFoundException.class)
    public ResponseEntity<String> handleNotFound(InvestigationNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}
