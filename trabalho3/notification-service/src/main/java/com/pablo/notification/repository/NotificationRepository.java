package com.pablo.notification.repository;

import com.pablo.notification.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for managing notifications
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    
    /**
     * Find all notifications for a patient
     * @param patientId the ID of the patient
     * @return a list of notifications for the patient
     */
    List<Notification> findByPatientId(UUID patientId);
    
    /**
     * Find all notifications for a consultation
     * @param consultationId the ID of the consultation
     * @return a list of notifications for the consultation
     */
    List<Notification> findByConsultationId(UUID consultationId);
    
    /**
     * Find all notifications with a specific status
     * @param notificationStatus the status of the notifications
     * @return a list of notifications with the specified status
     */
    List<Notification> findByNotificationStatus(String notificationStatus);
}