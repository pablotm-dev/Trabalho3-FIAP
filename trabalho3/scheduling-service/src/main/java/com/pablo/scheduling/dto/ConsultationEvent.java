package com.pablo.scheduling.dto;

import com.pablo.scheduling.model.ConsultationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for sending consultation events to Kafka
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationEvent {
    
    private UUID consultationId;
    private UUID patientId;
    private String patientName;
    private String patientEmail;
    private String patientPhoneNumber;
    private UUID doctorId;
    private String doctorName;
    private LocalDateTime scheduledDate;
    private LocalDateTime endDate;
    private ConsultationStatus status;
    private String reason;
    private String eventType; // CREATED, UPDATED, CANCELLED
    private LocalDateTime eventTime;
}