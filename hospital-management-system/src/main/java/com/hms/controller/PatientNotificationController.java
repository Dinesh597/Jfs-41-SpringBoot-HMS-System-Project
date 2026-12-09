
package com.hms.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.AppUser;
import com.hms.entity.Notification;
import com.hms.entity.Patient;
import com.hms.repository.NotificationRepository;
import com.hms.repository.PatientRepository;
import com.hms.repository.UserRepository;

@Controller
@RequestMapping("/patient/notifications")
public class PatientNotificationController {

	private final NotificationRepository notificationRepository;
	private final PatientRepository patientRepository;
	private final UserRepository userRepository;

	public PatientNotificationController(NotificationRepository notificationRepository,
			PatientRepository patientRepository, UserRepository userRepository) {

		this.notificationRepository = notificationRepository;
		this.patientRepository = patientRepository;
		this.userRepository = userRepository;
	}

	// Get the logged-in patient's profile
	private Patient getLoggedInPatient(Principal principal) {

		AppUser user = userRepository.findByUsername(principal.getName()).orElse(null);

		if (user == null) {
			return null;
		}

		return patientRepository.findByUser(user).orElse(null);
	}

	// 1. View patient notifications
	@GetMapping
	public String viewNotifications(Principal principal, Model model) {

		Patient patient = getLoggedInPatient(principal);

		if (patient == null) {
			return "redirect:/patient/dashboard";
		}

		List<Notification> notifications = notificationRepository
				.findByPatientNameIgnoreCaseOrderByCreatedAtDesc(patient.getPatientName());

		long unreadCount = notificationRepository
				.countByPatientNameIgnoreCaseAndReadStatusFalse(patient.getPatientName());

		model.addAttribute("notifications", notifications);
		model.addAttribute("unreadCount", unreadCount);

		return "patient-notifications";
	}

	// 2. Mark notification as read
	@PostMapping("/read/{id}")
	public String markAsRead(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {

		Patient patient = getLoggedInPatient(principal);

		if (patient == null) {
			return "redirect:/patient/dashboard";
		}

		Notification notification = notificationRepository.findById(id).orElse(null);

		if (notification == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Notification not found.");

			return "redirect:/patient/notifications";
		}

		// Check notification ownership
		if (!notification.getPatientName().equalsIgnoreCase(patient.getPatientName())) {

			redirectAttributes.addFlashAttribute("errorMessage", "You cannot access this notification.");

			return "redirect:/patient/notifications";
		}

		notification.setReadStatus(true);
		notificationRepository.save(notification);

		redirectAttributes.addFlashAttribute("successMessage", "Notification marked as read.");

		return "redirect:/patient/notifications";
	}
}
