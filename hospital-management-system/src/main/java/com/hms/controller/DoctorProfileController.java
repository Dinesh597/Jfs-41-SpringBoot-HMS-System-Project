
package com.hms.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.AppUser;
import com.hms.entity.Doctor;
import com.hms.repository.DoctorRepository;
import com.hms.repository.UserRepository;

@Controller
@RequestMapping("/doctor/profile")
public class DoctorProfileController {

	private final DoctorRepository doctorRepository;
	private final UserRepository userRepository;

	public DoctorProfileController(DoctorRepository doctorRepository, UserRepository userRepository) {

		this.doctorRepository = doctorRepository;
		this.userRepository = userRepository;
	}

	// Get the logged-in doctor's profile
	private Doctor getLoggedInDoctor(Principal principal) {

		AppUser user = userRepository.findByUsername(principal.getName()).orElse(null);

		if (user == null) {
			return null;
		}

		return doctorRepository.findByUser(user).orElse(null);
	}

	// View doctor profile
	@GetMapping
	public String viewProfile(Principal principal, Model model, RedirectAttributes redirectAttributes) {

		Doctor doctor = getLoggedInDoctor(principal);

		if (doctor == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Doctor profile not found. Contact administrator.");

			return "redirect:/doctor/dashboard";
		}

		model.addAttribute("doctor", doctor);

		return "doctor-profile";
	}

	// Display edit profile page
	@GetMapping("/edit")
	public String editProfile(Principal principal, Model model, RedirectAttributes redirectAttributes) {

		Doctor doctor = getLoggedInDoctor(principal);

		if (doctor == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Doctor profile not found.");

			return "redirect:/doctor/dashboard";
		}

		model.addAttribute("doctor", doctor);

		return "edit-doctor-profile";
	}

	// Update logged-in doctor's profile
	@PostMapping("/update")
	public String updateProfile(Principal principal, @ModelAttribute Doctor updatedDoctor,
			RedirectAttributes redirectAttributes) {

		Doctor doctor = getLoggedInDoctor(principal);

		if (doctor == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Doctor profile not found.");

			return "redirect:/doctor/dashboard";
		}

		// Check whether another doctor already uses this email
		if (updatedDoctor.getEmail() != null) {

			Doctor existingDoctor = doctorRepository.findByEmail(updatedDoctor.getEmail()).orElse(null);

			if (existingDoctor != null && !existingDoctor.getId().equals(doctor.getId())) {

				redirectAttributes.addFlashAttribute("errorMessage", "This email address is already in use.");

				return "redirect:/doctor/profile/edit";
			}
		}

		// Update only permitted profile fields
		doctor.setDoctorName(updatedDoctor.getDoctorName());
		doctor.setSpecialization(updatedDoctor.getSpecialization());
		doctor.setQualification(updatedDoctor.getQualification());
		doctor.setExperienceYears(updatedDoctor.getExperienceYears());
		doctor.setPhone(updatedDoctor.getPhone());
		doctor.setEmail(updatedDoctor.getEmail());

		doctorRepository.save(doctor);

		redirectAttributes.addFlashAttribute("successMessage", "Your profile has been updated successfully!");

		return "redirect:/doctor/profile";
	}
}
