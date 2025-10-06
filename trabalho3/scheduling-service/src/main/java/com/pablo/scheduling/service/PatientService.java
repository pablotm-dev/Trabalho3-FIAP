package com.pablo.scheduling.service;

import com.pablo.scheduling.model.Patient;
import com.pablo.scheduling.model.User;
import com.pablo.scheduling.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing patients
 */
@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;

    /**
     * Find a patient by ID
     * @param id the ID of the patient to find
     * @return an Optional containing the patient if found
     */
    @Transactional(readOnly = true)
    public Optional<Patient> findById(UUID id) {
        return patientRepository.findById(id);
    }

    /**
     * Find a patient by user
     * @param user the user associated with the patient
     * @return an Optional containing the patient if found
     */
    @Transactional(readOnly = true)
    public Optional<Patient> findByUser(User user) {
        return patientRepository.findByUser(user);
    }

    /**
     * Find a patient by user ID
     * @param userId the ID of the user associated with the patient
     * @return an Optional containing the patient if found
     */
    @Transactional(readOnly = true)
    public Optional<Patient> findByUserId(UUID userId) {
        return patientRepository.findByUserId(userId);
    }

    /**
     * Find a patient by medical record number
     * @param medicalRecordNumber the medical record number to search for
     * @return an Optional containing the patient if found
     */
    @Transactional(readOnly = true)
    public Optional<Patient> findByMedicalRecordNumber(String medicalRecordNumber) {
        return patientRepository.findByMedicalRecordNumber(medicalRecordNumber);
    }

    /**
     * Get all patients
     * @return a list of all patients
     */
    @Transactional(readOnly = true)
    public List<Patient> findAll() {
        return patientRepository.findAll();
    }

    /**
     * Save a patient
     * @param patient the patient to save
     * @return the saved patient
     */
    @Transactional
    public Patient save(Patient patient) {
        return patientRepository.save(patient);
    }

    /**
     * Delete a patient by ID
     * @param id the ID of the patient to delete
     */
    @Transactional
    public void deleteById(UUID id) {
        patientRepository.deleteById(id);
    }

    /**
     * Check if a patient exists with the given medical record number
     * @param medicalRecordNumber the medical record number to check
     * @return true if a patient exists with the given medical record number, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean existsByMedicalRecordNumber(String medicalRecordNumber) {
        return patientRepository.existsByMedicalRecordNumber(medicalRecordNumber);
    }
}