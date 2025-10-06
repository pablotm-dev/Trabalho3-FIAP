package com.pablo.notification.controller;

import com.pablo.notification.model.Notification;
import com.pablo.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for notification endpoints
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Get all notifications for a patient
     * @param patientId the ID of the patient
     * @return a list of notifications for the patient
     */
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<Notification>> getNotificationsByPatient(@PathVariable UUID patientId) {
        log.info("Getting notifications for patient: {}", patientId);
        List<Notification> notifications = notificationService.findByPatientId(patientId);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Get all notifications for a consultation
     * @param consultationId the ID of the consultation
     * @return a list of notifications for the consultation
     */
    @GetMapping("/consultation/{consultationId}")
    public ResponseEntity<List<Notification>> getNotificationsByConsultation(@PathVariable UUID consultationId) {
        log.info("Getting notifications for consultation: {}", consultationId);
        List<Notification> notifications = notificationService.findByConsultationId(consultationId);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Get all notifications with a specific status
     * @param status the status of the notifications
     * @return a list of notifications with the specified status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Notification>> getNotificationsByStatus(@PathVariable String status) {
        log.info("Getting notifications with status: {}", status);
        List<Notification> notifications = notificationService.findByNotificationStatus(status);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Process pending notifications
     * @return a response indicating success
     */
    @PostMapping("/process")
    public ResponseEntity<String> processPendingNotifications() {
        log.info("Processing pending notifications");
        notificationService.processPendingNotifications();
        return ResponseEntity.ok("Pending notifications processed");
    }
}