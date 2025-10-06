package com.pablo.scheduling.repository;

import com.pablo.scheduling.model.Consultation;
import com.pablo.scheduling.model.Patient;
import com.pablo.scheduling.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repository for Consultation entity
 */
@Repository
public interface ConsultationRepository extends JpaRepository<Consultation, UUID> {
    
    /**
     * Find all consultations for a patient
     * @param patient the patient to find consultations for
     * @return a list of consultations for the patient
     */
    List<Consultation> findByPatient(Patient patient);
    
    /**
     * Find all consultations for a patient ID
     * @param patientId the ID of the patient to find consultations for
     * @return a list of consultations for the patient
     */
    List<Consultation> findByPatientId(UUID patientId);
    
    /**
     * Find all consultations for a doctor
     * @param doctor the doctor to find consultations for
     * @return a list of consultations for the doctor
     */
    List<Consultation> findByDoctor(User doctor);
    
    /**
     * Find all consultations for a doctor ID
     * @param doctorId the ID of the doctor to find consultations for
     * @return a list of consultations for the doctor
     */
    List<Consultation> findByDoctorId(UUID doctorId);
    
    /**
     * Find all future consultations for a patient
     * @param patient the patient to find consultations for
     * @param now the current date and time
     * @return a list of future consultations for the patient
     */
    List<Consultation> findByPatientAndScheduledDateAfterOrderByScheduledDateAsc(Patient patient, LocalDateTime now);
    
    /**
     * Find all future consultations for a patient ID
     * @param patientId the ID of the patient to find consultations for
     * @param now the current date and time
     * @return a list of future consultations for the patient
     */
    @Query("SELECT c FROM Consultation c WHERE c.patient.id = :patientId AND c.scheduledDate > :now ORDER BY c.scheduledDate ASC")
    List<Consultation> findFutureConsultationsByPatientId(@Param("patientId") UUID patientId, @Param("now") LocalDateTime now);
}