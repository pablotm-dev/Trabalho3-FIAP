package com.pablo.scheduling.repository;

import com.pablo.scheduling.model.Patient;
import com.pablo.scheduling.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Patient entity
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {
    
    /**
     * Find a patient by user
     * @param user the user associated with the patient
     * @return an Optional containing the patient if found
     */
    Optional<Patient> findByUser(User user);
    
    /**
     * Find a patient by user ID
     * @param userId the ID of the user associated with the patient
     * @return an Optional containing the patient if found
     */
    Optional<Patient> findByUserId(UUID userId);
    
    /**
     * Find a patient by medical record number
     * @param medicalRecordNumber the medical record number to search for
     * @return an Optional containing the patient if found
     */
    Optional<Patient> findByMedicalRecordNumber(String medicalRecordNumber);
    
    /**
     * Check if a patient exists with the given medical record number
     * @param medicalRecordNumber the medical record number to check
     * @return true if a patient exists with the given medical record number, false otherwise
     */
    boolean existsByMedicalRecordNumber(String medicalRecordNumber);
}