
package com.hms.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.Appointment;
import com.hms.entity.Patient;
import com.hms.entity.Doctor;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.PatientRepository;
import com.hms.repository.DoctorRepository;

@Controller
@RequestMapping("/receptionist/appointments")
public class ReceptionistAppointmentController {

	private final AppointmentRepository appointmentRepository;
	private final PatientRepository patientRepository;
	private final DoctorRepository doctorRepository;

	public ReceptionistAppointmentController(AppointmentRepository appointmentRepository,
			PatientRepository patientRepository, DoctorRepository doctorRepository) {

		this.appointmentRepository = appointmentRepository;
		this.patientRepository = patientRepository;
		this.doctorRepository = doctorRepository;
	}

	// Show appointment booking form
	@GetMapping("/book")
	public String showBookingForm(Model model) {

		model.addAttribute("patients", patientRepository.findAll());
		model.addAttribute("doctors", doctorRepository.findAll());

		return "receptionist-book-appointment";
	}

	// Save appointment
	@PostMapping("/book")
	public String bookAppointment(@RequestParam Long patientId, @RequestParam Long doctorId,
			@RequestParam LocalDate appointmentDate, @RequestParam LocalTime appointmentTime,
			@RequestParam String reason, RedirectAttributes redirectAttributes) {

		Patient patient = patientRepository.findById(patientId).orElse(null);
		Doctor doctor = doctorRepository.findById(doctorId).orElse(null);

		if (patient == null || doctor == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid patient and doctor.");
			return "redirect:/receptionist/appointments/book";
		}

		if (appointmentDate.isBefore(LocalDate.now())) {
			redirectAttributes.addFlashAttribute("errorMessage", "Appointment date cannot be in the past.");
			return "redirect:/receptionist/appointments/book";
		}

		Appointment appointment = new Appointment();

		appointment.setPatientName(patient.getPatientName());
		appointment.setDoctorName(doctor.getDoctorName());
		appointment.setAppointmentDate(appointmentDate);
		appointment.setAppointmentTime(appointmentTime);
		appointment.setReason(reason);
		appointment.setStatus("PENDING");

		appointmentRepository.save(appointment);

		redirectAttributes.addFlashAttribute("successMessage", "Appointment booked successfully!");

		return "redirect:/receptionist/appointments/book";
	}

	// View, search and paginate appointments
	@GetMapping
	public String viewAppointments(@RequestParam(defaultValue = "") String keyword,
			@RequestParam(defaultValue = "0") int page, Model model) {

		int pageSize = 5;

		List<Appointment> allAppointments;

		if (keyword == null || keyword.trim().isEmpty()) {

			allAppointments = appointmentRepository.findAll();

		} else {

			Map<Long, Appointment> results = new LinkedHashMap<>();

			List<Appointment> patientResults = appointmentRepository
					.findByPatientNameContainingIgnoreCase(keyword.trim());

			List<Appointment> doctorResults = appointmentRepository
					.findByDoctorNameContainingIgnoreCase(keyword.trim());

			for (Appointment appointment : patientResults) {
				results.put(appointment.getId(), appointment);
			}

			for (Appointment appointment : doctorResults) {
				results.put(appointment.getId(), appointment);
			}

			allAppointments = List.copyOf(results.values());
		}

		// Calculate pagination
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

		return "receptionist-appointments";
	}

	// Cancel pending appointment
	@PostMapping("/cancel/{id}")
	public String cancelAppointment(@PathVariable Long id, RedirectAttributes redirectAttributes) {

		Appointment appointment = appointmentRepository.findById(id).orElse(null);

		if (appointment == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Appointment not found.");
			return "redirect:/receptionist/appointments";
		}

		if (!"PENDING".equalsIgnoreCase(appointment.getStatus())) {
			redirectAttributes.addFlashAttribute("errorMessage", "Only pending appointments can be cancelled.");
			return "redirect:/receptionist/appointments";
		}

		appointment.setStatus("CANCELLED");
		appointmentRepository.save(appointment);

		redirectAttributes.addFlashAttribute("successMessage", "Appointment cancelled successfully.");

		return "redirect:/receptionist/appointments";
	}
}
