package com.tutorials.service;

import com.tutorials.dto.PatientCreateDTO;
import com.tutorials.model.Doctor;
import com.tutorials.model.Patient;
import com.tutorials.repository.DoctorRepository;
import com.tutorials.repository.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public PatientService(PatientRepository patientRepository, DoctorRepository doctorRepository) {
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public Optional<Patient> getPatientById(Long id) {
        return patientRepository.findByIdWithDoctor(id);
    }

    public Patient createPatient(PatientCreateDTO dto) {
        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));

        Patient p = new Patient();
        p.setName(dto.getName());
        p.setDisease(dto.getDisease());
        p.setDoctor(doctor);

        return patientRepository.save(p);
    }

    public Patient updatePatient(Long id, Patient patientDetails) {
        return patientRepository.findById(id).map(patient -> {
            patient.setName(patientDetails.getName());
            patient.setDisease(patientDetails.getDisease());
            if (patientDetails.getDoctor() != null && patientDetails.getDoctor().getId() != null) {
                Doctor newDoctor = doctorRepository.findById(patientDetails.getDoctor().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
                patient.setDoctor(newDoctor);
            }
            return patientRepository.save(patient);
        }).orElse(null);
    }

    public void deletePatient(Long id) {
        patientRepository.deleteById(id);
    }
}

