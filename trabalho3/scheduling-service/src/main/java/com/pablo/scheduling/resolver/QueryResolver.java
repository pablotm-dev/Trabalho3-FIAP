package com.pablo.scheduling.resolver;

import com.pablo.scheduling.model.Consultation;
import com.pablo.scheduling.model.Patient;
import com.pablo.scheduling.model.Role;
import com.pablo.scheduling.model.User;
import com.pablo.scheduling.service.ConsultationService;
import com.pablo.scheduling.service.PatientService;
import com.pablo.scheduling.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.UUID;

/**
 * GraphQL Query Resolver
 */
@Controller
@RequiredArgsConstructor
public class QueryResolver {

    private final UserService userService;
    private final PatientService patientService;
    private final ConsultationService consultationService;

    /**
     * Get the current authenticated user
     * @param user the authenticated user
     * @return the current user
     */
    @QueryMapping
    public User me(@AuthenticationPrincipal User user) {
        return user;
    }

    /**
     * Get all consultations for a patient
     * @param patientId the ID of the patient
     * @param user the authenticated user
     * @return a list of consultations for the patient
     */
    @QueryMapping
    public List<Consultation> consultationsByPatient(@Argument UUID patientId, @AuthenticationPrincipal User user) {
        // Check if the user is authorized to view the patient's consultations
        checkPatientAccessAuthorization(patientId, user);
        
        return consultationService.findByPatientId(patientId);
    }

    /**
     * Get future consultations for a patient
     * @param patientId the ID of the patient
     * @param user the authenticated user
     * @return a list of future consultations for the patient
     */
    @QueryMapping
    public List<Consultation> futureConsultationsByPatient(@Argument UUID patientId, @AuthenticationPrincipal User user) {
        // Check if the user is authorized to view the patient's consultations
        checkPatientAccessAuthorization(patientId, user);
        
        return consultationService.findFutureConsultationsByPatientId(patientId);
    }

    /**
     * Get a specific consultation by ID
     * @param id the ID of the consultation
     * @param user the authenticated user
     * @return the consultation if found
     */
    @QueryMapping
    public Consultation consultation(@Argument UUID id, @AuthenticationPrincipal User user) {
        Consultation consultation = consultationService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Consultation not found with ID: " + id));
        
        // Check if the user is authorized to view the consultation
        checkConsultationAccessAuthorization(consultation, user);
        
        return consultation;
    }

    /**
     * Get all patients (for doctors and nurses)
     * @return a list of all patients
     */
    @QueryMapping
    @PreAuthorize("hasAnyRole('DOCTOR', 'NURSE')")
    public List<Patient> patients() {
        return patientService.findAll();
    }

    /**
     * Get a specific patient by ID
     * @param id the ID of the patient
     * @param user the authenticated user
     * @return the patient if found
     */
    @QueryMapping
    public Patient patient(@Argument UUID id, @AuthenticationPrincipal User user) {
        Patient patient = patientService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found with ID: " + id));
        
        // Check if the user is authorized to view the patient
        checkPatientAccessAuthorization(patient.getId(), user);
        
        return patient;
    }

    /**
     * Check if the user is authorized to access a patient's data
     * @param patientId the ID of the patient
     * @param user the authenticated user
     * @throws AccessDeniedException if the user is not authorized
     */
    private void checkPatientAccessAuthorization(UUID patientId, User user) {
        // Doctors and nurses can access any patient
        if (user.getRole() == Role.DOCTOR || user.getRole() == Role.NURSE) {
            return;
        }
        
        // Patients can only access their own data
        if (user.getRole() == Role.PATIENT) {
            Patient patient = patientService.findByUserId(user.getId())
                    .orElseThrow(() -> new IllegalStateException("Patient record not found for user: " + user.getId()));
            
            if (!patient.getId().equals(patientId)) {
                throw new AccessDeniedException("You are not authorized to access this patient's data");
            }
        }
    }

    /**
     * Check if the user is authorized to access a consultation
     * @param consultation the consultation
     * @param user the authenticated user
     * @throws AccessDeniedException if the user is not authorized
     */
    private void checkConsultationAccessAuthorization(Consultation consultation, User user) {
        // Doctors and nurses can access any consultation
        if (user.getRole() == Role.DOCTOR || user.getRole() == Role.NURSE) {
            return;
        }
        
        // Patients can only access their own consultations
        if (user.getRole() == Role.PATIENT) {
            Patient patient = patientService.findByUserId(user.getId())
                    .orElseThrow(() -> new IllegalStateException("Patient record not found for user: " + user.getId()));
            
            if (!consultation.getPatient().getId().equals(patient.getId())) {
                throw new AccessDeniedException("You are not authorized to access this consultation");
            }
        }
    }
}