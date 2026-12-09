
package com.hms.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.AppUser;
import com.hms.entity.Appointment;
import com.hms.entity.Doctor;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.UserRepository;
import com.hms.service.NotificationService;

@Controller
@RequestMapping("/doctor/appointments")
public class DoctorAppointmentController {

	private final AppointmentRepository appointmentRepository;
	private final DoctorRepository doctorRepository;
	private final UserRepository userRepository;
	private final NotificationService notificationService;

	public DoctorAppointmentController(AppointmentRepository appointmentRepository, DoctorRepository doctorRepository,
			UserRepository userRepository, NotificationService notificationService) {

		this.appointmentRepository = appointmentRepository;
		this.doctorRepository = doctorRepository;
		this.userRepository = userRepository;
		this.notificationService = notificationService;
	}

	private Doctor getLoggedInDoctor(Principal principal) {

		AppUser user = userRepository.findByUsername(principal.getName()).orElse(null);

		if (user == null) {
			return null;
		}

		return doctorRepository.findByUser(user).orElse(null);
	}

	@GetMapping
	public String viewAppointments(Principal principal, @RequestParam(defaultValue = "") String keyword,
			@RequestParam(defaultValue = "0") int page, Model model) {

		Doctor doctor = getLoggedInDoctor(principal);

		int pageSize = 5;

		if (doctor == null) {

			Pageable pageable = PageRequest.of(0, pageSize);

			Page<Appointment> emptyAppointments = new PageImpl<>(List.of(), pageable, 0);

			model.addAttribute("errorMessage", "Doctor profile not found. Contact administrator.");

			model.addAttribute("appointments", emptyAppointments);
			model.addAttribute("keyword", keyword);
			model.addAttribute("totalAppointments", 0);
			model.addAttribute("pendingAppointments", 0);
			model.addAttribute("approvedAppointments", 0);
			model.addAttribute("cancelledAppointments", 0);

			return "doctor-appointments";
		}

		// Get appointments assigned to the logged-in doctor.
		List<Appointment> allAppointments = appointmentRepository.findByDoctorNameIgnoreCase(doctor.getDoctorName());

		model.addAttribute("doctor", doctor);

		// Appointment statistics.
		model.addAttribute("totalAppointments", allAppointments.size());

		model.addAttribute("pendingAppointments",
				allAppointments.stream().filter(a -> "PENDING".equalsIgnoreCase(a.getStatus())).count());

		model.addAttribute("approvedAppointments",
				allAppointments.stream().filter(a -> "APPROVED".equalsIgnoreCase(a.getStatus())).count());

		model.addAttribute("cancelledAppointments",
				allAppointments.stream().filter(a -> "CANCELLED".equalsIgnoreCase(a.getStatus())).count());

		// Search by patient name.
		List<Appointment> filteredAppointments;

		if (keyword == null || keyword.trim().isEmpty()) {

			filteredAppointments = allAppointments;

		} else {

			String searchKeyword = keyword.trim();

			filteredAppointments = allAppointments.stream().filter(a -> a.getPatientName() != null
					&& a.getPatientName().toLowerCase().contains(searchKeyword.toLowerCase())).toList();
		}

		// Pagination: 5 appointments per page.
		int totalItems = filteredAppointments.size();

		int totalPages = (int) Math.ceil((double) totalItems / pageSize);

		int currentPage = Math.max(page, 0);

		if (totalPages > 0 && currentPage >= totalPages) {
			currentPage = totalPages - 1;
		}

		Pageable pageable = PageRequest.of(currentPage, pageSize);

		int start = (int) pageable.getOffset();
		int end = Math.min(start + pageSize, totalItems);

		List<Appointment> pageContent = filteredAppointments.subList(start, end);

		Page<Appointment> appointments = new PageImpl<>(pageContent, pageable, totalItems);

		model.addAttribute("appointments", appointments);
		model.addAttribute("keyword", keyword);
		model.addAttribute("currentPage", currentPage);
		model.addAttribute("totalPages", totalPages);

		return "doctor-appointments";
	}

	@PostMapping("/status/{id}")
	public String updateAppointmentStatus(@PathVariable Long id, @RequestParam String status, Principal principal,
			RedirectAttributes redirectAttributes) {

		Doctor doctor = getLoggedInDoctor(principal);

		if (doctor == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Doctor profile not found.");

			return "redirect:/doctor/appointments";
		}

		Appointment appointment = appointmentRepository.findById(id).orElse(null);

		if (appointment == null || !appointment.getDoctorName().equalsIgnoreCase(doctor.getDoctorName())) {

			redirectAttributes.addFlashAttribute("errorMessage", "Appointment not found or access denied.");

			return "redirect:/doctor/appointments";
		}

		if (!"PENDING".equalsIgnoreCase(appointment.getStatus())) {
			redirectAttributes.addFlashAttribute("errorMessage", "Only pending appointments can be updated.");

			return "redirect:/doctor/appointments";
		}

		if (!"APPROVED".equals(status) && !"CANCELLED".equals(status)) {

			redirectAttributes.addFlashAttribute("errorMessage", "Invalid appointment status.");

			return "redirect:/doctor/appointments";
		}

		appointment.setStatus(status);
		appointmentRepository.save(appointment);

		// Create notification for the patient.
		if ("APPROVED".equals(status)) {

			notificationService.createNotification(appointment.getPatientName(), "Your appointment with Dr. "
					+ doctor.getDoctorName() + " on " + appointment.getAppointmentDate() + " has been approved.",
					"APPOINTMENT");

		} else if ("CANCELLED".equals(status)) {

			notificationService
					.createNotification(appointment.getPatientName(),
							"Your appointment with Dr. " + doctor.getDoctorName() + " on "
									+ appointment.getAppointmentDate() + " has been cancelled by the doctor.",
							"APPOINTMENT");
		}

		redirectAttributes.addFlashAttribute("successMessage",
				"Appointment " + status.toLowerCase() + " successfully!");

		return "redirect:/doctor/appointments";
	}
}
