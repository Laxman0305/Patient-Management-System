package com.hospital.patient.dto;

import java.time.LocalDate;
import lombok.Data;

@Data
public class PatientRequest {
    private String name;
    private Integer age;
    private String gender;
    private String ward;
    private String department;
    private String doctor;
    private LocalDate admissionDate;
    private String status;
}
