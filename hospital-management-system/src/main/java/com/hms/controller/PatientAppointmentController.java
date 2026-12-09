
package com.hms.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;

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
import com.hms.entity.Patient;

import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.PatientRepository;
import com.hms.repository.UserRepository;

import com.hms.service.NotificationService;

@Controller
@RequestMapping("/patient/appointments")
public class PatientAppointmentController {

	private final AppointmentRepository appointmentRepository;
	private final DoctorRepository doctorRepository;
	private final PatientRepository patientRepository;
	private final UserRepository userRepository;
	private final NotificationService notificationService;

	public PatientAppointmentController(AppointmentRepository appointmentRepository, DoctorRepository doctorRepository,
			PatientRepository patientRepository, UserRepository userRepository,
			NotificationService notificationService) {

		this.appointmentRepository = appointmentRepository;
		this.doctorRepository = doctorRepository;
		this.patientRepository = patientRepository;
		this.userRepository = userRepository;
		this.notificationService = notificationService;
	}

	private Patient getLoggedInPatient(Principal principal) {

		AppUser user = userRepository.findByUsername(principal.getName()).orElse(null);

		if (user == null) {
			return null;
		}

		return patientRepository.findByUser(user).orElse(null);
	}

	// 1. Show appointment booking page
	@GetMapping("/book")
	public String showBookingForm(Model model, Principal principal) {

		Patient patient = getLoggedInPatient(principal);

		if (patient == null) {
			return "redirect:/patient/dashboard";
		}

		model.addAttribute("doctors", doctorRepository.findAll());
		model.addAttribute("appointment", new Appointment());

		return "patient-book-appointment";
	}

	// 2. Save new appointment
	@PostMapping("/book")
	public String bookAppointment(@RequestParam Long doctorId, @RequestParam LocalDate appointmentDate,
			@RequestParam String appointmentTime, @RequestParam String reason, Principal principal,
			RedirectAttributes redirectAttributes) {

		Patient patient = getLoggedInPatient(principal);

		if (patient == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Patient profile not found.");

			return "redirect:/patient/dashboard";
		}

		Doctor doctor = doctorRepository.findById(doctorId).orElse(null);

		if (doctor == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid doctor.");

			return "redirect:/patient/appointments/book";
		}

		if (appointmentDate.isBefore(LocalDate.now())) {
			redirectAttributes.addFlashAttribute("errorMessage", "Select today or a future date.");

			return "redirect:/patient/appointments/book";
		}

		if (reason == null || reason.trim().isEmpty()) {
			redirectAttributes.addFlashAttribute("errorMessage", "Please enter appointment reason.");

			return "redirect:/patient/appointments/book";
		}

		LocalTime time;

		try {
			time = LocalTime.parse(appointmentTime);
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("errorMessage", "Invalid appointment time.");

			return "redirect:/patient/appointments/book";
		}

		Appointment appointment = new Appointment();

		appointment.setPatientName(patient.getPatientName());
		appointment.setDoctorName(doctor.getDoctorName());
		appointment.setAppointmentDate(appointmentDate);
		appointment.setAppointmentTime(time);
		appointment.setReason(reason.trim());
		appointment.setStatus("PENDING");

		appointmentRepository.save(appointment);

		redirectAttributes.addFlashAttribute("successMessage", "Appointment booked successfully!");

		return "redirect:/patient/appointments";
	}

	// 3. View appointments with search and pagination
	@GetMapping
	public String viewAppointments(Principal principal, @RequestParam(defaultValue = "") String keyword,
			@RequestParam(defaultValue = "0") int page, Model model) {

		Patient patient = getLoggedInPatient(principal);

		if (patient == null) {
			return "redirect:/patient/dashboard";
		}

		int pageSize = 5;

		List<Appointment> allAppointments = appointmentRepository.findByPatientNameIgnoreCase(patient.getPatientName());

		// Search by doctor name, reason, or status
		if (keyword != null && !keyword.trim().isEmpty()) {

			String searchKeyword = keyword.trim().toLowerCase(Locale.ROOT);

			allAppointments = allAppointments.stream()
					.filter(appointment -> (appointment.getDoctorName() != null
							&& appointment.getDoctorName().toLowerCase(Locale.ROOT).contains(searchKeyword))
							|| (appointment.getReason() != null
									&& appointment.getReason().toLowerCase(Locale.ROOT).contains(searchKeyword))
							|| (appointment.getStatus() != null
									&& appointment.getStatus().toLowerCase(Locale.ROOT).contains(searchKeyword)))
					.toList();
		}

		int totalItems = allAppointments.size();

		int totalPages = (int) Math.ceil((double) totalItems / pageSize);

		int currentPage = Math.max(page, 0);

		if (totalPages > 0 && currentPage >= totalPages) {
			currentPage = totalPages - 1;
		}

		Pageable pageable = PageRequest.of(currentPage, pageSize);

		int start = (int) pageable.getOffset();

		int end = Math.min(start + pageSize, totalItems);

		List<Appointment> pageContent = allAppointments.subList(start, end);

		Page<Appointment> appointments = new PageImpl<>(pageContent, pageable, totalItems);

		model.addAttribute("appointments", appointments);
		model.addAttribute("keyword", keyword);
		model.addAttribute("currentPage", currentPage);
		model.addAttribute("totalPages", totalPages);

		return "patient-appointments";
	}

	// 4. Cancel a pending appointment
	@PostMapping("/cancel/{id}")
	public String cancelAppointment(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {

		Patient patient = getLoggedInPatient(principal);

		if (patient == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Patient profile not found.");

			return "redirect:/patient/dashboard";
		}

		Appointment appointment = appointmentRepository.findById(id).orElse(null);

		if (appointment == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Appointment not found.");

			return "redirect:/patient/appointments";
		}

		if (!appointment.getPatientName().equalsIgnoreCase(patient.getPatientName())) {

			redirectAttributes.addFlashAttribute("errorMessage", "You cannot cancel this appointment.");

			return "redirect:/patient/appointments";
		}

		if (!"PENDING".equalsIgnoreCase(appointment.getStatus())) {

			redirectAttributes.addFlashAttribute("errorMessage", "Only pending appointments can be cancelled.");

			return "redirect:/patient/appointments";
		}

		appointment.setStatus("CANCELLED");

		appointmentRepository.save(appointment);

		notificationService.createNotification(
				patient.getPatientName(), "You have successfully cancelled your appointment with Dr. "
						+ appointment.getDoctorName() + " scheduled for " + appointment.getAppointmentDate() + ".",
				"APPOINTMENT");

		redirectAttributes.addFlashAttribute("successMessage", "Appointment cancelled successfully!");

		return "redirect:/patient/appointments";
	}
}
