
package com.hms.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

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
import com.hms.entity.Prescription;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.PrescriptionRepository;
import com.hms.repository.UserRepository;
import com.hms.service.NotificationService;

@Controller
@RequestMapping("/doctor/prescriptions")
public class DoctorPrescriptionController {

	private final AppointmentRepository appointmentRepository;
	private final PrescriptionRepository prescriptionRepository;
	private final DoctorRepository doctorRepository;
	private final UserRepository userRepository;
	private final NotificationService notificationService;

	public DoctorPrescriptionController(AppointmentRepository appointmentRepository,
			PrescriptionRepository prescriptionRepository, DoctorRepository doctorRepository,
			UserRepository userRepository, NotificationService notificationService) {

		this.appointmentRepository = appointmentRepository;
		this.prescriptionRepository = prescriptionRepository;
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

	// View prescriptions with search and pagination
	@GetMapping
	public String viewPrescriptions(Principal principal, @RequestParam(defaultValue = "") String keyword,
			@RequestParam(defaultValue = "0") int page, Model model) {

		Doctor doctor = getLoggedInDoctor(principal);

		if (doctor == null) {

			model.addAttribute("errorMessage", "Doctor profile not found. Contact administrator.");

			model.addAttribute("appointments", List.of());

			Pageable pageable = PageRequest.of(0, 5);
			Page<Prescription> emptyPage = new PageImpl<>(List.of(), pageable, 0);

			model.addAttribute("prescriptions", emptyPage);
			model.addAttribute("keyword", keyword);
			model.addAttribute("totalPrescriptions", 0);

			return "doctor-prescriptions";
		}

		// Get approved appointments for this doctor
		List<Appointment> appointments = appointmentRepository
				.findByDoctorNameIgnoreCaseAndStatus(doctor.getDoctorName(), "APPROVED");

		// Get all prescriptions created by this doctor
		List<Prescription> allPrescriptions = prescriptionRepository.findByDoctorNameIgnoreCase(doctor.getDoctorName());

		// Search by patient name or medicine name
		List<Prescription> filteredPrescriptions = allPrescriptions.stream()
				.filter(prescription -> keyword == null || keyword.trim().isEmpty()
						|| (prescription.getPatientName() != null
								&& prescription.getPatientName().toLowerCase().contains(keyword.trim().toLowerCase()))
						|| (prescription.getMedicineName() != null
								&& prescription.getMedicineName().toLowerCase().contains(keyword.trim().toLowerCase())))
				.collect(Collectors.toList());

		// Pagination: 5 prescriptions per page
		int pageSize = 5;

		int totalItems = filteredPrescriptions.size();

		int totalPages = (int) Math.ceil((double) totalItems / pageSize);

		int currentPage = Math.max(page, 0);

		if (totalPages > 0 && currentPage >= totalPages) {
			currentPage = totalPages - 1;
		}

		Pageable pageable = PageRequest.of(currentPage, pageSize);

		int start = (int) pageable.getOffset();
		int end = Math.min(start + pageSize, totalItems);

		List<Prescription> pageContent = filteredPrescriptions.subList(start, end);

		Page<Prescription> prescriptions = new PageImpl<>(pageContent, pageable, totalItems);

		model.addAttribute("doctor", doctor);
		model.addAttribute("appointments", appointments);
		model.addAttribute("prescriptions", prescriptions);
		model.addAttribute("keyword", keyword);

		// Total count is based on all prescriptions, not just search results
		model.addAttribute("totalPrescriptions", allPrescriptions.size());

		model.addAttribute("currentPage", currentPage);
		model.addAttribute("totalPages", totalPages);

		return "doctor-prescriptions";
	}

	// Create a prescription
	@PostMapping("/add")
	public String addPrescription(@RequestParam Long appointmentId, @RequestParam String medicineName,
			@RequestParam String dosage, @RequestParam String frequency, @RequestParam String duration,
			@RequestParam(required = false) String instructions, Principal principal,
			RedirectAttributes redirectAttributes) {

		Doctor doctor = getLoggedInDoctor(principal);

		if (doctor == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Doctor profile not found.");

			return "redirect:/doctor/prescriptions";
		}

		Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);

		// Verify appointment belongs to this doctor
		if (appointment == null || appointment.getDoctorName() == null
				|| !appointment.getDoctorName().equalsIgnoreCase(doctor.getDoctorName())) {

			redirectAttributes.addFlashAttribute("errorMessage", "Appointment not found or access denied.");

			return "redirect:/doctor/prescriptions";
		}

		// Only approved appointments can receive prescriptions
		if (!"APPROVED".equalsIgnoreCase(appointment.getStatus())) {

			redirectAttributes.addFlashAttribute("errorMessage",
					"Prescriptions can only be created for approved appointments.");

			return "redirect:/doctor/prescriptions";
		}

		// Validate required fields
		if (medicineName == null || medicineName.isBlank() || dosage == null || dosage.isBlank() || frequency == null
				|| frequency.isBlank() || duration == null || duration.isBlank()) {

			redirectAttributes.addFlashAttribute("errorMessage", "Please fill in all required prescription fields.");

			return "redirect:/doctor/prescriptions";
		}

		Prescription prescription = new Prescription();

		prescription.setDoctorName(doctor.getDoctorName());
		prescription.setPatientName(appointment.getPatientName());
		prescription.setMedicineName(medicineName.trim());
		prescription.setDosage(dosage.trim());
		prescription.setFrequency(frequency.trim());
		prescription.setDuration(duration.trim());
		prescription.setInstructions(instructions);
		prescription.setPrescribedDate(LocalDate.now());
		prescription.setAppointment(appointment);

		// Save prescription
		prescriptionRepository.save(prescription);

		// Notify patient about the new prescription
		notificationService.createNotification(appointment.getPatientName(), "A new prescription has been added by Dr. "
				+ doctor.getDoctorName() + ". Please check your Medical Records.", "PRESCRIPTION");

		redirectAttributes.addFlashAttribute("successMessage", "Prescription created successfully!");

		return "redirect:/doctor/prescriptions";
	}
}
