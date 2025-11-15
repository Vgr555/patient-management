package com.pm.patientservice.service;

import com.pm.patientservice.dto.PatientRequestDTO;
import com.pm.patientservice.dto.PatientResponseDTO;
import com.pm.patientservice.exception.EmailAlreadyExistsException;
import com.pm.patientservice.exception.PatientDoesNotExistException;
import com.pm.patientservice.mapper.PatientMapper;
import com.pm.patientservice.model.Patient;
import com.pm.patientservice.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatientService {
    private final PatientRepository patientRepository;

    public List<PatientResponseDTO> getAllPatients() {
        List<Patient> patients = patientRepository.findAll();
        List<PatientResponseDTO> patientResponseDTOList = new ArrayList<>();
        for(Patient p : patients){
            PatientResponseDTO dto = PatientMapper.toPatientResponseDTO(p);
            patientResponseDTOList.add(dto);
        }
        return patientResponseDTOList;
    }

    public PatientResponseDTO createPatient(PatientRequestDTO patientRequestDTO) {
        if(patientRepository.existsByEmail(patientRequestDTO.getEmail())){
            throw new EmailAlreadyExistsException("Email " + patientRequestDTO.getEmail() + " already exists");
        }
        Patient patient = PatientMapper.toPatient(patientRequestDTO);
        Patient savedPatient = patientRepository.save(patient);
        return PatientMapper.toPatientResponseDTO(savedPatient);
    }

    public PatientResponseDTO updatePatient(UUID id, PatientRequestDTO patientRequestDTO) {
        Optional<Patient> retrievedPatient = patientRepository.findById(id);
        if(retrievedPatient.isEmpty()){
            throw new PatientDoesNotExistException("Patient with id " + id + " does not exist!");
        }
        if(patientRepository.existsByEmailAndIdNot(patientRequestDTO.getEmail(), id)){
            throw new EmailAlreadyExistsException("Email " + patientRequestDTO.getEmail() + " already exists");
        }
        retrievedPatient.get().setName(patientRequestDTO.getName());
        retrievedPatient.get().setEmail(patientRequestDTO.getEmail());
        retrievedPatient.get().setAddress(patientRequestDTO.getAddress());
        retrievedPatient.get().setDateOfBirth(LocalDate.parse(patientRequestDTO.getDateOfBirth()));
        Patient updatedPatient = patientRepository.save(retrievedPatient.get());
        return PatientMapper.toPatientResponseDTO(updatedPatient);
    }

    public void deletePatient(UUID id) {
        Optional<Patient> retrievedPatient = patientRepository.findById(id);
        if(retrievedPatient.isEmpty()){
            throw new PatientDoesNotExistException("Patient with id " + id + " does not exist!");
        }
        patientRepository.deleteById(id);
    }
}
