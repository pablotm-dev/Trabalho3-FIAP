package com.pablo.scheduling.dto;

import com.pablo.scheduling.model.ConsultationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for updating an existing consultation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateConsultationInput {

    @NotNull(message = "Consultation ID is required")
    private UUID id;

    private UUID doctorId;

    private String scheduledDate;

    private String endDate;

    private ConsultationStatus status;

    private String reason;

    private String notes;
}
