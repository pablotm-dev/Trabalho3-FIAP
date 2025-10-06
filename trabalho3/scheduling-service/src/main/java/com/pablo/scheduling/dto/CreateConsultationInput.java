package com.pablo.scheduling.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for creating a new consultation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateConsultationInput {

    @NotNull(message = "Patient ID is required")
    private UUID patientId;

    @NotNull(message = "Doctor ID is required")
    private UUID doctorId;

    @NotNull(message = "Scheduled date is required")
    private String scheduledDate;

    @NotNull(message = "End date is required")
    private String endDate;

    @NotBlank(message = "Reason is required")
    private String reason;

    private String notes;
}
