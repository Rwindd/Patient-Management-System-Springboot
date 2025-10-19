package com.Patient_Management_System.Patient_Management_System.service;

import com.Patient_Management_System.Patient_Management_System.Exception.EmailAlreadyExistsException;
import com.Patient_Management_System.Patient_Management_System.Exception.PatientNotFoundException;
import com.Patient_Management_System.Patient_Management_System.Repository.PatientRepository;
import com.Patient_Management_System.Patient_Management_System.dto.PatientRequestDTO;
import com.Patient_Management_System.Patient_Management_System.dto.PatientResponseDTO;
import com.Patient_Management_System.Patient_Management_System.mapper.PatientMapper;
import com.Patient_Management_System.Patient_Management_System.model.Patient;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class PatientService {

    private PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<PatientResponseDTO> getPatients() {
        List<Patient> patients = patientRepository.findAll();
        List<PatientResponseDTO> patientResponseDTOs = patients.stream()
                .map(n -> PatientMapper.toDTO(n)).toList();
        return patientResponseDTOs;
    }

    public PatientResponseDTO createPatient(PatientRequestDTO patientRequestDTO) {
        if (patientRepository.existsByEmail(patientRequestDTO.getEmail())) {
            throw new EmailAlreadyExistsException("A patient with this email already exist" + patientRequestDTO.getEmail());
        }

        //here we're converting the PatientRequestDTO to Patient
        Patient newPatient = patientRepository.save(PatientMapper.toModel(patientRequestDTO));

        //and now the converted Patient should be converted to PatientResponseDTO
        return PatientMapper.toDTO(newPatient);

        //Step 1 : PatientRequestDTO -> Patient`
        //Step 2 : Patient -> PatientResponseDTO
    }

    public PatientResponseDTO updatePatient(UUID id,
                                            PatientRequestDTO patientRequestDTO) {

        Patient patient = patientRepository.findById(id).orElseThrow(
                ()-> new PatientNotFoundException("Patient with this id {} not found"+ id)
        );

        //check if the email is already present in the db
        if (patientRepository.existsByEmailAndIdNot(patientRequestDTO.getEmail(),id)) {
            throw new EmailAlreadyExistsException("A patient with this email already exist"
                    + patientRequestDTO.getEmail());
        }

        //now update
        patient.setName(patientRequestDTO.getName());
        patient.setAddress(patientRequestDTO.getAddress());
        patient.setEmail(patientRequestDTO.getEmail());
        patient.setDateOfBirth(LocalDate.parse(patientRequestDTO.getDateOfBirth()));

        Patient updatedPatient = patientRepository.save(patient);
        return PatientMapper.toDTO(updatedPatient);
    }

    public void deletePatient(UUID id){
          Patient patient = patientRepository.findById(id).orElseThrow(
                ()-> new PatientNotFoundException("Patient with this id {} not found"+ id)
        );
          patientRepository.deleteById(id);
    }

}
