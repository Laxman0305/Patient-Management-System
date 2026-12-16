package com.hospital.patient.service;

import java.time.LocalDate;
import java.util.List;
import com.hospital.patient.dto.PatientRequest;
import com.hospital.patient.entity.Patient;
import com.hospital.patient.exception.*;
import com.hospital.patient.repository.PatientRepository;
import org.springframework.stereotype.Service;

@Service
public class PatientService {
    private final PatientRepository repo;

    public PatientService(PatientRepository repo) {
        this.repo = repo;
    }

    public List<Patient> search(String name, String ward, String department, String doctor) {
        return repo.search(name.trim(), ward, department, doctor);
    }

    public Patient add(PatientRequest r) {
        return save(new Patient(), r);
    }

    public Patient edit(Long id, PatientRequest r) {
        return save(find(id), r);
    }

    public Patient discharge(Long id) {
        Patient p = find(id);
        if ("Discharged".equals(p.getStatus()))
            throw new PatientAlreadyDischargedException("Patient is already discharged");
        p.setStatus("Discharged");
        return repo.save(p);
    }

    public void delete(Long id) {
        repo.delete(find(id));
    }

    private Patient find(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new PatientNotFoundException("Patient not found with id " + id));
    }

    private Patient save(Patient p, PatientRequest r) {
        String name = r.getName() == null ? "" : r.getName().trim();
        if (!name.matches("[A-Za-z]+( +[A-Za-z]+)*"))
            throw new InvalidNameException("Name is required and must contain letters only");
        if (r.getAge() == null || r.getAge() < 0 || r.getAge() > 120)
            throw new InvalidAgeException("Age is required and must be between 0 and 120");
        check("Gender", r.getGender(), "Male", "Female", "Other");
        check("Ward", r.getWard(), "General", "ICU", "Emergency", "Maternity", "Pediatric");
        check("Department", r.getDepartment(), "Cardiology", "Neurology", "Orthopedics", "Pediatrics", "General Medicine");
        check("Doctor", r.getDoctor(), "Dr. Rao", "Dr. Sharma", "Dr. Iyer", "Dr. Khan", "Dr. Thomas");
        check("Status", r.getStatus(), "Admitted", "Discharged");
        if (r.getAdmissionDate() == null || r.getAdmissionDate().isAfter(LocalDate.now()))
            throw new InvalidAdmissionDateException("Admission date is required and cannot be in the future");

        p.setName(name);
        p.setAge(r.getAge());
        p.setGender(r.getGender());
        p.setWard(r.getWard());
        p.setDepartment(r.getDepartment());
        p.setDoctor(r.getDoctor());
        p.setAdmissionDate(r.getAdmissionDate());
        p.setStatus(r.getStatus());
        return repo.save(p);
    }

    private void check(String field, String value, String... allowed) {
        if (value == null || !List.of(allowed).contains(value))
            throw new InvalidSelectionException(field + " is required, select from the list");
    }
}
