
package com.hms.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.Patient;
import com.hms.repository.PatientRepository;

@Controller
@RequestMapping("/receptionist/patients")
public class ReceptionistPatientController {

	private final PatientRepository patientRepository;

	public ReceptionistPatientController(PatientRepository patientRepository) {
		this.patientRepository = patientRepository;
	}

	// Display patient registration form
	@GetMapping("/register")
	public String showRegistrationForm(Model model) {

		model.addAttribute("patient", new Patient());

		return "receptionist-register-patient";
	}

	// Register a new patient
	@PostMapping("/register")
	public String registerPatient(@RequestParam String patientName, @RequestParam int age, @RequestParam String gender,
			@RequestParam String email, @RequestParam String phone, @RequestParam String address,
			RedirectAttributes redirectAttributes) {

		if (patientName.trim().isEmpty() || email.trim().isEmpty()) {

			redirectAttributes.addFlashAttribute("errorMessage", "Patient name and email are required.");

			return "redirect:/receptionist/patients/register";
		}

		if (age <= 0 || age > 120) {

			redirectAttributes.addFlashAttribute("errorMessage", "Please enter a valid patient age.");

			return "redirect:/receptionist/patients/register";
		}

		if (patientRepository.findByEmail(email.trim()).isPresent()) {

			redirectAttributes.addFlashAttribute("errorMessage", "A patient with this email already exists.");

			return "redirect:/receptionist/patients/register";
		}

		Patient patient = new Patient();

		patient.setPatientName(patientName.trim());
		patient.setAge(age);
		patient.setGender(gender);
		patient.setEmail(email.trim());
		patient.setPhone(phone.trim());
		patient.setAddress(address.trim());
		patient.setUser(null);

		patientRepository.save(patient);

		redirectAttributes.addFlashAttribute("successMessage", "Patient registered successfully!");

		return "redirect:/receptionist/patients/register";
	}

	// View, search and paginate patients
	@GetMapping
	public String viewPatients(@RequestParam(defaultValue = "") String keyword,
			@RequestParam(defaultValue = "0") int page, Model model) {

		int pageSize = 5;

		Pageable pageable = PageRequest.of(Math.max(page, 0), pageSize);

		Page<Patient> patients;

		if (keyword == null || keyword.trim().isEmpty()) {

			patients = patientRepository.findAll(pageable);

		} else {

			patients = patientRepository.findByPatientNameContainingIgnoreCase(keyword.trim(), pageable);
		}

		model.addAttribute("patients", patients);
		model.addAttribute("keyword", keyword);

		return "receptionist-patients";
	}

	// View individual patient details
	@GetMapping("/details")
	public String patientDetails(@RequestParam Long id, Model model, RedirectAttributes redirectAttributes) {

		Patient patient = patientRepository.findById(id).orElse(null);

		if (patient == null) {

			redirectAttributes.addFlashAttribute("errorMessage", "Patient record not found.");

			return "redirect:/receptionist/patients";
		}

		model.addAttribute("patient", patient);

		return "receptionist-patient-details";
	}
}
