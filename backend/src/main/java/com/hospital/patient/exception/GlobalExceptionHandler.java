package com.hospital.patient.exception;

import com.hospital.patient.dto.ResponseStructure;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(PatientNotFoundException.class)
    public ResponseEntity<ResponseStructure<Object>> notFound(RuntimeException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler({ InvalidNameException.class, InvalidAgeException.class,
            InvalidSelectionException.class, InvalidAdmissionDateException.class })
    public ResponseEntity<ResponseStructure<Object>> badRequest(RuntimeException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(PatientAlreadyDischargedException.class)
    public ResponseEntity<ResponseStructure<Object>> conflict(RuntimeException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseStructure<Object>> unreadable() {
        return build(HttpStatus.BAD_REQUEST, "Age must be a whole number and date must be YYYY-MM-DD");
    }

    private ResponseEntity<ResponseStructure<Object>> build(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ResponseStructure<>(status.value(), message, null));
    }
}
