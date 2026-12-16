package com.hospital.patient.exception;

public class PatientAlreadyDischargedException extends RuntimeException {
    public PatientAlreadyDischargedException(String message) {
        super(message);
    }
}
