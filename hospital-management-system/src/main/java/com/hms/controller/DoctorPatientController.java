
package com.hms.controller;

import java.security.Principal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.hms.entity.AppUser;
import com.hms.entity.Appointment;
import com.hms.entity.Doctor;
import com.hms.entity.Patient;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.PatientRepository;
import com.hms.repository.UserRepository;

@Controller
@RequestMapping("/doctor/patients")
public class DoctorPatientController {

	private final AppointmentRepository appointmentRepository;
	private final DoctorRepository doctorRepository;
	private final PatientRepository patientRepository;
	private final UserRepository userRepository;

	public DoctorPatientController(AppointmentRepository appointmentRepository, DoctorRepository doctorRepository,
			PatientRepository patientRepository, UserRepository userRepository) {

		this.appointmentRepository = appointmentRepository;
		this.doctorRepository = doctorRepository;
		this.patientRepository = patientRepository;
		this.userRepository = userRepository;
	}

	@GetMapping
	public String viewPatients(Principal principal, @RequestParam(defaultValue = "") String keyword,
			@RequestParam(defaultValue = "0") int page, Model model) {

		AppUser user = userRepository.findByUsername(principal.getName()).orElse(null);

		if (user == null) {
			return "redirect:/doctor/dashboard";
		}

		Doctor doctor = doctorRepository.findByUser(user).orElse(null);

		int pageSize = 5;

		if (doctor == null) {

			Pageable pageable = PageRequest.of(0, pageSize);
			Page<Patient> emptyPatients = new PageImpl<>(List.of(), pageable, 0);

			model.addAttribute("errorMessage", "Doctor profile not found. Contact administrator.");
			model.addAttribute("patients", emptyPatients);
			model.addAttribute("keyword", keyword);
			model.addAttribute("totalPatients", 0);

			return "doctor-patients";
		}

		// Get approved appointments assigned to this doctor.
		List<Appointment> appointments = appointmentRepository
				.findByDoctorNameIgnoreCaseAndStatus(doctor.getDoctorName(), "APPROVED");

		// Collect patient names from approved appointments.
		Set<String> patientNames = appointments.stream().map(Appointment::getPatientName).filter(name -> name != null)
				.map(String::trim).collect(Collectors.toSet());

		// Get patient records belonging to approved appointments.
		List<Patient> allPatients = patientRepository.findAll().stream()
				.filter(patient -> patient.getPatientName() != null)
				.filter(patient -> patientNames.contains(patient.getPatientName().trim())).collect(Collectors.toList());

		// Search by patient name.
		List<Patient> filteredPatients;

		if (keyword == null || keyword.trim().isEmpty()) {

			filteredPatients = allPatients;

		} else {

			String searchKeyword = keyword.trim();

			filteredPatients = allPatients.stream()
					.filter(patient -> patient.getPatientName().toLowerCase().contains(searchKeyword.toLowerCase()))
					.collect(Collectors.toList());
		}

		// Pagination: 5 patients per page.
		int totalItems = filteredPatients.size();

		int totalPages = (int) Math.ceil((double) totalItems / pageSize);

		int currentPage = Math.max(page, 0);

		if (totalPages > 0 && currentPage >= totalPages) {
			currentPage = totalPages - 1;
		}

		Pageable pageable = PageRequest.of(currentPage, pageSize);

		int start = (int) pageable.getOffset();
		int end = Math.min(start + pageSize, totalItems);

		List<Patient> pageContent = filteredPatients.subList(start, end);

		Page<Patient> patients = new PageImpl<>(pageContent, pageable, totalItems);

		model.addAttribute("doctor", doctor);
		model.addAttribute("patients", patients);
		model.addAttribute("keyword", keyword);
		model.addAttribute("totalPatients", allPatients.size());
		model.addAttribute("currentPage", currentPage);
		model.addAttribute("totalPages", totalPages);

		return "doctor-patients";
	}
}
