package com.pablo.notification.service;

import com.pablo.notification.model.Notification;
import com.pablo.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing notifications
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;

    /**
     * Create a new notification
     * @param notification the notification to create
     * @return the created notification
     */
    @Transactional
    public Notification createNotification(Notification notification) {
        log.info("Creating notification for consultation: {}", notification.getConsultationId());

        // Check if notification with this ID already exists
        if (notification.getId() != null) {
            Notification existingNotification = notificationRepository.findById(notification.getId()).orElse(null);
            if (existingNotification != null) {
                log.info("Notification already exists with ID: {}", notification.getId());

                // Update existing notification with new values
                existingNotification.setConsultationId(notification.getConsultationId());
                existingNotification.setPatientId(notification.getPatientId());
                existingNotification.setPatientName(notification.getPatientName());
                existingNotification.setPatientEmail(notification.getPatientEmail());
                existingNotification.setPatientPhone(notification.getPatientPhone());
                existingNotification.setDoctorId(notification.getDoctorId());
                existingNotification.setDoctorName(notification.getDoctorName());
                existingNotification.setScheduledDate(notification.getScheduledDate());
                existingNotification.setEndDate(notification.getEndDate());
                existingNotification.setStatus(notification.getStatus());
                existingNotification.setReason(notification.getReason());
                existingNotification.setNotificationType(notification.getNotificationType());
                existingNotification.setNotificationStatus(notification.getNotificationStatus());

                return notificationRepository.save(existingNotification);
            }
        }

        // For new entities, just save directly
        return notificationRepository.save(notification);
    }

    /**
     * Get all notifications
     * @return a list of all notifications
     */
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    /**
     * Get a notification by ID
     * @param id the ID of the notification
     * @return the notification, or null if not found
     */
    public Notification getNotificationById(UUID id) {
        return notificationRepository.findById(id).orElse(null);
    }

    /**
     * Get all notifications for a patient
     * @param patientId the ID of the patient
     * @return a list of notifications for the patient
     */
    public List<Notification> getNotificationsByPatientId(UUID patientId) {
        return notificationRepository.findByPatientId(patientId);
    }

    /**
     * Get all notifications for a consultation
     * @param consultationId the ID of the consultation
     * @return a list of notifications for the consultation
     */
    public List<Notification> getNotificationsByConsultationId(UUID consultationId) {
        return notificationRepository.findByConsultationId(consultationId);
    }

    /**
     * Get all pending notifications
     * @return a list of pending notifications
     */
    public List<Notification> getPendingNotifications() {
        return notificationRepository.findByNotificationStatus("PENDING");
    }

    /**
     * Mark a notification as sent
     * @param id the ID of the notification
     * @return the updated notification
     */
    @Transactional
    public Notification markNotificationAsSent(UUID id) {
        return notificationRepository.findById(id)
                .map(notification -> {
                    notification.setNotificationStatus("SENT");
                    notification.setSentAt(LocalDateTime.now());
                    return notificationRepository.save(notification);
                })
                .orElse(null);
    }
    /**
     * Find all notifications for a patient
     * @param patientId the ID of the patient
     * @return a list of notifications for the patient
     */
    public List<Notification> findByPatientId(UUID patientId) {
        return getNotificationsByPatientId(patientId);
    }

    /**
     * Find all notifications for a consultation
     * @param consultationId the ID of the consultation
     * @return a list of notifications for the consultation
     */
    public List<Notification> findByConsultationId(UUID consultationId) {
        return getNotificationsByConsultationId(consultationId);
    }

    /**
     * Find all notifications with a specific status
     * @param notificationStatus the status of the notifications
     * @return a list of notifications with the specified status
     */
    public List<Notification> findByNotificationStatus(String notificationStatus) {
        return notificationRepository.findByNotificationStatus(notificationStatus);
    }

    /**
     * Process all pending notifications
     * This method gets all pending notifications and marks them as sent
     */
    @Transactional
    public void processPendingNotifications() {
        log.info("Processing pending notifications");
        List<Notification> pendingNotifications = getPendingNotifications();
        log.info("Found {} pending notifications", pendingNotifications.size());

        for (Notification notification : pendingNotifications) {
            try {
                markNotificationAsSent(notification.getId());
                log.info("Marked notification as sent: {}", notification.getId());
            } catch (Exception e) {
                log.error("Error marking notification as sent: {}", notification.getId(), e);
            }
        }
    }
}
