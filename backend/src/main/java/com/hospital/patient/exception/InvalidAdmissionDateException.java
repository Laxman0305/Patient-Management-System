package com.hospital.patient.exception;

public class InvalidAdmissionDateException extends RuntimeException {
    public InvalidAdmissionDateException(String message) {
        super(message);
    }
}
