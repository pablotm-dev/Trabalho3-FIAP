package com.pablo.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for receiving consultation events from Kafka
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
    private String status;
    private String reason;
    private String eventType; // CREATED, UPDATED, CANCELLED
    private LocalDateTime eventTime;
}