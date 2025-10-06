package com.pablo.notification.listener;

import com.pablo.notification.dto.ConsultationEvent;
import com.pablo.notification.model.Notification;
import com.pablo.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Kafka listener for consultation events
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ConsultationEventListener {

    private final NotificationService notificationService;

    /**
     * Listen for consultation events from Kafka
     * @param event the consultation event
     */
    @KafkaListener(topics = "consultation-events", groupId = "notification-service")
    public void handleConsultationEvent(ConsultationEvent event) {
        log.info("Received consultation event: {}", event);

        try {
            // Create a notification based on the event
            Notification notification = createNotificationFromEvent(event);

            // Save the notification
            notificationService.createNotification(notification);

            log.info("Created notification for consultation: {}", event.getConsultationId());
        } catch (Exception e) {
            log.error("Error processing consultation event: {}", e.getMessage(), e);
        }
    }

    /**
     * Create a notification from a consultation event
     * @param event the consultation event
     * @return the created notification
     */
    private Notification createNotificationFromEvent(ConsultationEvent event) {
        String notificationType = determineNotificationType(event.getEventType());

        // Generate a deterministic ID based on consultation ID and event type
        // This ensures that the same event always produces the same notification ID
        UUID deterministicId = generateDeterministicId(event.getConsultationId(), event.getEventType());

        return Notification.builder()
                .id(deterministicId)
                .consultationId(event.getConsultationId())
                .patientId(event.getPatientId())
                .patientName(event.getPatientName())
                .patientEmail(event.getPatientEmail())
                .patientPhone(event.getPatientPhoneNumber())
                .doctorId(event.getDoctorId())
                .doctorName(event.getDoctorName())
                .scheduledDate(event.getScheduledDate())
                .endDate(event.getEndDate())
                .status(event.getStatus())
                .reason(event.getReason())
                .notificationType(notificationType)
                .notificationStatus("PENDING")
                .build();
    }

    /**
     * Determine the notification type based on the event type
     * @param eventType the event type
     * @return the notification type
     */
    private String determineNotificationType(String eventType) {
        switch (eventType) {
            case "CREATED":
                return "APPOINTMENT_CREATED";
            case "UPDATED":
                return "APPOINTMENT_UPDATED";
            case "CANCELLED":
                return "APPOINTMENT_CANCELLED";
            default:
                return "APPOINTMENT_NOTIFICATION";
        }
    }

    /**
     * Generate a deterministic UUID based on consultation ID and event type
     * This ensures that the same event always produces the same notification ID
     * @param consultationId the consultation ID
     * @param eventType the event type
     * @return a deterministic UUID
     */
    private UUID generateDeterministicId(UUID consultationId, String eventType) {
        // Create a string that uniquely identifies this notification
        String uniqueKey = consultationId.toString() + "-" + eventType;

        // Use UUID version 5 (name-based) with the namespace for URLs
        // This will generate the same UUID for the same input string
        return UUID.nameUUIDFromBytes(uniqueKey.getBytes());
    }
}
