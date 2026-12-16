package com.hospital.patient.controller;

import java.util.List;
import com.hospital.patient.dto.*;
import com.hospital.patient.entity.Patient;
import com.hospital.patient.service.PatientService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/patients")
public class PatientController {
    private final PatientService service;

    public PatientController(PatientService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ResponseStructure<List<Patient>>> list(
            @RequestParam(defaultValue = "") String name, @RequestParam(defaultValue = "") String ward,
            @RequestParam(defaultValue = "") String department, @RequestParam(defaultValue = "") String doctor) {
        return reply(HttpStatus.OK, "Patients fetched", service.search(name, ward, department, doctor));
    }

    @PostMapping
    public ResponseEntity<ResponseStructure<Patient>> add(@RequestBody PatientRequest r) {
        return reply(HttpStatus.CREATED, "Patient added", service.add(r));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseStructure<Patient>> edit(@PathVariable Long id, @RequestBody PatientRequest r) {
        return reply(HttpStatus.OK, "Patient updated", service.edit(id, r));
    }

    @PatchMapping("/{id}/discharge")
    public ResponseEntity<ResponseStructure<Patient>> discharge(@PathVariable Long id) {
        return reply(HttpStatus.OK, "Patient discharged", service.discharge(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseStructure<Void>> delete(@PathVariable Long id) {
        service.delete(id);
        return reply(HttpStatus.OK, "Patient deleted", null);
    }

    private <T> ResponseEntity<ResponseStructure<T>> reply(HttpStatus status, String message, T data) {
        return ResponseEntity.status(status).body(new ResponseStructure<>(status.value(), message, data));
    }
}
