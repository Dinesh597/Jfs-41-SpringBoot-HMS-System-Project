
package com.hms.service;

import org.springframework.stereotype.Service;

import com.hms.entity.Notification;
import com.hms.repository.NotificationRepository;

@Service
public class NotificationService {

	private final NotificationRepository notificationRepository;

	public NotificationService(NotificationRepository notificationRepository) {
		this.notificationRepository = notificationRepository;
	}

	// Create and save a patient notification
	public void createNotification(String patientName, String message, String type) {

		if (patientName == null || patientName.trim().isEmpty()) {
			return;
		}

		if (message == null || message.trim().isEmpty()) {
			return;
		}

		Notification notification = new Notification();

		notification.setPatientName(patientName.trim());
		notification.setMessage(message.trim());
		notification.setType(type);
		notification.setReadStatus(false);

		notificationRepository.save(notification);
	}
}
