package com.Patient_Management_System.Patient_Management_System.Repository;

import com.Patient_Management_System.Patient_Management_System.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PatientRepository extends JpaRepository<Patient, UUID> {
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, UUID id);
   // Patient findById(UUID id);
}
