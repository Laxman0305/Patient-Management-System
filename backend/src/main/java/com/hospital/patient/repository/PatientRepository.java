package com.hospital.patient.repository;

import com.hospital.patient.entity.Patient;

import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    @Query("""
        select p from Patient p
        where lower(p.name) like lower(concat('%', :name, '%'))
          and (:ward = '' or p.ward = :ward)
          and (:department = '' or p.department = :department)
          and (:doctor = '' or p.doctor = :doctor)
        order by p.id desc""")
    List<Patient> search(@Param("name") String name, @Param("ward") String ward,
            @Param("department") String department, @Param("doctor") String doctor);
}
