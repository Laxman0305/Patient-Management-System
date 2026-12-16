package com.hospital.patient.entity;

import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "patients")
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private Integer age;

    private String gender;

    private String ward;

    private String department;

    private String doctor;

    private LocalDate admissionDate;

    private String status = "Admitted";
}
