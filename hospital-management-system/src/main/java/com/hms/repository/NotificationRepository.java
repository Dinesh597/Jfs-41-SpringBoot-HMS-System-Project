
package com.hms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hms.entity.Notification;

@Repository
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    // Get all notifications for a patient, newest first
    List<Notification> findByPatientNameIgnoreCaseOrderByCreatedAtDesc(
            String patientName);

    // Count unread notifications
    long countByPatientNameIgnoreCaseAndReadStatusFalse(
            String patientName);
}
