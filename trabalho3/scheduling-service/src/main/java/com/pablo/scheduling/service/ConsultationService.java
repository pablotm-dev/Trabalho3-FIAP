package com.pablo.scheduling.service;

import com.pablo.scheduling.dto.ConsultationEvent;
import com.pablo.scheduling.model.Consultation;
import com.pablo.scheduling.model.ConsultationStatus;
import com.pablo.scheduling.model.Patient;
import com.pablo.scheduling.model.User;
import com.pablo.scheduling.repository.ConsultationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing consultations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final KafkaTemplate<String, ConsultationEvent> kafkaTemplate;
    
    private static final String CONSULTATION_TOPIC = "consultation-events";

    /**
     * Find a consultation by ID
     * @param id the ID of the consultation to find
     * @return an Optional containing the consultation if found
     */
    @Transactional(readOnly = true)
    public Optional<Consultation> findById(UUID id) {
        return consultationRepository.findById(id);
    }

    /**
     * Find all consultations for a patient
     * @param patient the patient to find consultations for
     * @return a list of consultations for the patient
     */
    @Transactional(readOnly = true)
    public List<Consultation> findByPatient(Patient patient) {
        return consultationRepository.findByPatient(patient);
    }

    /**
     * Find all consultations for a patient ID
     * @param patientId the ID of the patient to find consultations for
     * @return a list of consultations for the patient
     */
    @Transactional(readOnly = true)
    public List<Consultation> findByPatientId(UUID patientId) {
        return consultationRepository.findByPatientId(patientId);
    }

    /**
     * Find all future consultations for a patient
     * @param patient the patient to find consultations for
     * @return a list of future consultations for the patient
     */
    @Transactional(readOnly = true)
    public List<Consultation> findFutureConsultationsByPatient(Patient patient) {
        return consultationRepository.findByPatientAndScheduledDateAfterOrderByScheduledDateAsc(
                patient, LocalDateTime.now());
    }

    /**
     * Find all future consultations for a patient ID
     * @param patientId the ID of the patient to find consultations for
     * @return a list of future consultations for the patient
     */
    @Transactional(readOnly = true)
    public List<Consultation> findFutureConsultationsByPatientId(UUID patientId) {
        return consultationRepository.findFutureConsultationsByPatientId(patientId, LocalDateTime.now());
    }

    /**
     * Find all consultations for a doctor
     * @param doctor the doctor to find consultations for
     * @return a list of consultations for the doctor
     */
    @Transactional(readOnly = true)
    public List<Consultation> findByDoctor(User doctor) {
        return consultationRepository.findByDoctor(doctor);
    }

    /**
     * Find all consultations for a doctor ID
     * @param doctorId the ID of the doctor to find consultations for
     * @return a list of consultations for the doctor
     */
    @Transactional(readOnly = true)
    public List<Consultation> findByDoctorId(UUID doctorId) {
        return consultationRepository.findByDoctorId(doctorId);
    }

    /**
     * Create a new consultation
     * @param consultation the consultation to create
     * @return the created consultation
     */
    @Transactional
    public Consultation createConsultation(Consultation consultation) {
        consultation.setStatus(ConsultationStatus.SCHEDULED);
        Consultation savedConsultation = consultationRepository.save(consultation);
        
        // Send event to Kafka
        sendConsultationEvent(savedConsultation, "CREATED");
        
        return savedConsultation;
    }

    /**
     * Update an existing consultation
     * @param consultation the consultation to update
     * @return the updated consultation
     */
    @Transactional
    public Consultation updateConsultation(Consultation consultation) {
        Consultation savedConsultation = consultationRepository.save(consultation);
        
        // Send event to Kafka
        sendConsultationEvent(savedConsultation, "UPDATED");
        
        return savedConsultation;
    }

    /**
     * Cancel a consultation
     * @param consultationId the ID of the consultation to cancel
     * @param updatedBy the user who is cancelling the consultation
     * @return the cancelled consultation
     */
    @Transactional
    public Consultation cancelConsultation(UUID consultationId, User updatedBy) {
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new IllegalArgumentException("Consultation not found with ID: " + consultationId));
        
        consultation.setStatus(ConsultationStatus.CANCELLED);
        consultation.setUpdatedBy(updatedBy);
        
        Consultation savedConsultation = consultationRepository.save(consultation);
        
        // Send event to Kafka
        sendConsultationEvent(savedConsultation, "CANCELLED");
        
        return savedConsultation;
    }

    /**
     * Delete a consultation by ID
     * @param id the ID of the consultation to delete
     */
    @Transactional
    public void deleteById(UUID id) {
        consultationRepository.deleteById(id);
    }

    /**
     * Send a consultation event to Kafka
     * @param consultation the consultation to send an event for
     * @param eventType the type of event (CREATED, UPDATED, CANCELLED)
     */
    private void sendConsultationEvent(Consultation consultation, String eventType) {
        try {
            Patient patient = consultation.getPatient();
            User doctor = consultation.getDoctor();
            
            ConsultationEvent event = ConsultationEvent.builder()
                    .consultationId(consultation.getId())
                    .patientId(patient.getId())
                    .patientName(patient.getUser().getFirstName() + " " + patient.getUser().getLastName())
                    .patientEmail(patient.getUser().getEmail())
                    .patientPhoneNumber(patient.getPhoneNumber())
                    .doctorId(doctor.getId())
                    .doctorName(doctor.getFirstName() + " " + doctor.getLastName())
                    .scheduledDate(consultation.getScheduledDate())
                    .endDate(consultation.getEndDate())
                    .status(consultation.getStatus())
                    .reason(consultation.getReason())
                    .eventType(eventType)
                    .eventTime(LocalDateTime.now())
                    .build();
            
            kafkaTemplate.send(CONSULTATION_TOPIC, event);
            log.info("Sent consultation event: {}", event);
        } catch (Exception e) {
            log.error("Error sending consultation event to Kafka", e);
        }
    }
}