
package com.hms.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.AppUser;
import com.hms.entity.Patient;
import com.hms.repository.PatientRepository;
import com.hms.repository.UserRepository;

@Controller
@RequestMapping("/patient/profile")
public class PatientProfileController {

	private final PatientRepository patientRepository;
	private final UserRepository userRepository;

	public PatientProfileController(PatientRepository patientRepository, UserRepository userRepository) {

		this.patientRepository = patientRepository;
		this.userRepository = userRepository;
	}

	// Get logged-in patient's profile
	private Patient getLoggedInPatient(Principal principal) {

		AppUser user = userRepository.findByUsername(principal.getName()).orElse(null);

		if (user == null) {
			return null;
		}

		return patientRepository.findByUser(user).orElse(null);
	}

	// View patient profile
	@GetMapping
	public String viewProfile(Principal principal, Model model) {

		Patient patient = getLoggedInPatient(principal);

		if (patient == null) {
			model.addAttribute("errorMessage", "Patient profile not found. Contact administrator.");

			return "patient-profile";
		}

		model.addAttribute("patient", patient);

		return "patient-profile";
	}

	// Open edit profile page
	@GetMapping("/edit")
	public String editProfile(Principal principal, Model model, RedirectAttributes redirectAttributes) {

		Patient patient = getLoggedInPatient(principal);

		if (patient == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Patient profile not found.");

			return "redirect:/patient/profile";
		}

		model.addAttribute("patient", patient);

		return "edit-patient-profile";
	}

	// Update patient profile
	@PostMapping("/update")
	public String updateProfile(@ModelAttribute Patient updatedPatient, Principal principal,
			RedirectAttributes redirectAttributes) {

		Patient patient = getLoggedInPatient(principal);

		if (patient == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Patient profile not found.");

			return "redirect:/patient/profile";
		}

		// Check duplicate email
		Patient existingPatient = patientRepository.findByEmail(updatedPatient.getEmail()).orElse(null);

		if (existingPatient != null && !existingPatient.getId().equals(patient.getId())) {

			redirectAttributes.addFlashAttribute("errorMessage", "Email already exists!");

			return "redirect:/patient/profile/edit";
		}

		// Update allowed fields
		patient.setPatientName(updatedPatient.getPatientName());
		patient.setAge(updatedPatient.getAge());
		patient.setGender(updatedPatient.getGender());
		patient.setEmail(updatedPatient.getEmail());
		patient.setPhone(updatedPatient.getPhone());
		patient.setAddress(updatedPatient.getAddress());

		patientRepository.save(patient);

		redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");

		return "redirect:/patient/profile";
	}
}
