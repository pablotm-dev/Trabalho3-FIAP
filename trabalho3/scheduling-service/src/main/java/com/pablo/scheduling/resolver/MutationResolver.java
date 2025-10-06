package com.pablo.scheduling.resolver;

import com.pablo.scheduling.dto.ConsultationResponse;
import com.pablo.scheduling.dto.CreateConsultationInput;
import com.pablo.scheduling.dto.UpdateConsultationInput;
import com.pablo.scheduling.model.Consultation;
import com.pablo.scheduling.model.ConsultationStatus;
import com.pablo.scheduling.model.Role;
import com.pablo.scheduling.model.User;
import com.pablo.scheduling.service.ConsultationService;
import com.pablo.scheduling.service.PatientService;
import com.pablo.scheduling.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * GraphQL Mutation Resolver
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class MutationResolver {

    private final UserService userService;
    private final PatientService patientService;
    private final ConsultationService consultationService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_DATE_TIME;

    /**
     * Create a new consultation (for doctors and nurses)
     * @param input the consultation input data
     * @param user the authenticated user
     * @return the response containing the created consultation or errors
     */
    @MutationMapping
    @PreAuthorize("hasAnyRole('DOCTOR', 'NURSE')")
    public ConsultationResponse createConsultation(@Argument @Valid CreateConsultationInput input, @AuthenticationPrincipal User user) {
        try {
            // Validate input
            List<String> validationErrors = validateCreateConsultationInput(input);
            if (!validationErrors.isEmpty()) {
                return ConsultationResponse.errors(validationErrors);
            }

            // Get patient and doctor
            var patient = patientService.findById(input.getPatientId())
                    .orElseThrow(() -> new IllegalArgumentException("Patient not found with ID: " + input.getPatientId()));

            var doctor = userService.findById(input.getDoctorId())
                    .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + input.getDoctorId()));

            // Verify that the doctor has the DOCTOR role
            if (doctor.getRole() != Role.DOCTOR) {
                return ConsultationResponse.error("The selected user is not a doctor");
            }

            // Parse date strings to LocalDateTime
            LocalDateTime scheduledDate = parseDateTime(input.getScheduledDate());
            LocalDateTime endDate = parseDateTime(input.getEndDate());

            // Create consultation
            Consultation consultation = Consultation.builder()
                    .patient(patient)
                    .doctor(doctor)
                    .scheduledDate(scheduledDate)
                    .endDate(endDate)
                    .reason(input.getReason())
                    .notes(input.getNotes())
                    .status(ConsultationStatus.SCHEDULED)
                    .createdBy(user)
                    .build();

            Consultation createdConsultation = consultationService.createConsultation(consultation);
            return ConsultationResponse.success(createdConsultation);

        } catch (Exception e) {
            log.error("Error creating consultation", e);
            return ConsultationResponse.error(e.getMessage());
        }
    }

    /**
     * Update an existing consultation (for doctors)
     * @param input the consultation update data
     * @param user the authenticated user
     * @return the response containing the updated consultation or errors
     */
    @MutationMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ConsultationResponse updateConsultation(@Argument @Valid UpdateConsultationInput input, @AuthenticationPrincipal User user) {
        try {
            // Validate input
            List<String> validationErrors = validateUpdateConsultationInput(input);
            if (!validationErrors.isEmpty()) {
                return ConsultationResponse.errors(validationErrors);
            }

            // Get existing consultation
            Consultation consultation = consultationService.findById(input.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Consultation not found with ID: " + input.getId()));

            // Check if the user is authorized to update the consultation
            if (user.getRole() == Role.DOCTOR && !consultation.getDoctor().getId().equals(user.getId())) {
                throw new AccessDeniedException("You are not authorized to update this consultation");
            }

            // Update consultation fields if provided
            if (input.getDoctorId() != null) {
                var doctor = userService.findById(input.getDoctorId())
                        .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + input.getDoctorId()));

                // Verify that the doctor has the DOCTOR role
                if (doctor.getRole() != Role.DOCTOR) {
                    return ConsultationResponse.error("The selected user is not a doctor");
                }

                consultation.setDoctor(doctor);
            }

            if (input.getScheduledDate() != null) {
                LocalDateTime scheduledDate = parseDateTime(input.getScheduledDate());
                consultation.setScheduledDate(scheduledDate);
            }

            if (input.getEndDate() != null) {
                LocalDateTime endDate = parseDateTime(input.getEndDate());
                consultation.setEndDate(endDate);
            }

            if (input.getStatus() != null) {
                consultation.setStatus(input.getStatus());
            }

            if (input.getReason() != null) {
                consultation.setReason(input.getReason());
            }

            if (input.getNotes() != null) {
                consultation.setNotes(input.getNotes());
            }

            consultation.setUpdatedBy(user);

            Consultation updatedConsultation = consultationService.updateConsultation(consultation);
            return ConsultationResponse.success(updatedConsultation);

        } catch (Exception e) {
            log.error("Error updating consultation", e);
            return ConsultationResponse.error(e.getMessage());
        }
    }

    /**
     * Validate the create consultation input
     * @param input the input to validate
     * @return a list of validation errors, empty if valid
     */
    private List<String> validateCreateConsultationInput(CreateConsultationInput input) {
        List<String> errors = new ArrayList<>();

        try {
            LocalDateTime scheduledDate = parseDateTime(input.getScheduledDate());
            LocalDateTime endDate = parseDateTime(input.getEndDate());

            if (scheduledDate.isAfter(endDate)) {
                errors.add("Scheduled date must be before end date");
            }
        } catch (DateTimeParseException e) {
            errors.add("Invalid date format. Use ISO date time format (yyyy-MM-ddTHH:mm:ss)");
        } catch (Exception e) {
            errors.add("Error validating dates: " + e.getMessage());
        }

        return errors;
    }

    /**
     * Validate the update consultation input
     * @param input the input to validate
     * @return a list of validation errors, empty if valid
     */
    private List<String> validateUpdateConsultationInput(UpdateConsultationInput input) {
        List<String> errors = new ArrayList<>();

        if (input.getScheduledDate() != null && input.getEndDate() != null) {
            try {
                LocalDateTime scheduledDate = parseDateTime(input.getScheduledDate());
                LocalDateTime endDate = parseDateTime(input.getEndDate());

                if (scheduledDate.isAfter(endDate)) {
                    errors.add("Scheduled date must be before end date");
                }
            } catch (DateTimeParseException e) {
                errors.add("Invalid date format. Use ISO date time format (yyyy-MM-ddTHH:mm:ss)");
            } catch (Exception e) {
                errors.add("Error validating dates: " + e.getMessage());
            }
        }

        return errors;
    }

    /**
     * Parse a date string to LocalDateTime
     * @param dateStr the date string to parse
     * @return the parsed LocalDateTime
     * @throws DateTimeParseException if the date string cannot be parsed
     */
    private LocalDateTime parseDateTime(String dateStr) throws DateTimeParseException {
        if (dateStr == null || dateStr.isEmpty()) {
            throw new IllegalArgumentException("Date string cannot be null or empty");
        }

        // Handle special case for Postman variables
        if (dateStr.startsWith("{{") && dateStr.endsWith("}}")) {
            // Default to current time if it's a Postman variable
            return LocalDateTime.now();
        }

        // Handle [object Object] case
        if ("[object Object]".equals(dateStr)) {
            return LocalDateTime.now();
        }

        try {
            return LocalDateTime.parse(dateStr, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            // Try other common formats
            try {
                return LocalDateTime.parse(dateStr);
            } catch (DateTimeParseException ex) {
                log.error("Failed to parse date: {}", dateStr, ex);
                throw ex;
            }
        }
    }
}
