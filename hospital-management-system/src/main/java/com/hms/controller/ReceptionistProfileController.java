
package com.hms.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.AppUser;
import com.hms.entity.Receptionist;
import com.hms.repository.UserRepository;
import com.hms.repository.ReceptionistRepository;

@Controller
@RequestMapping("/receptionist/profile")
public class ReceptionistProfileController {

	private final UserRepository userRepository;
	private final ReceptionistRepository receptionistRepository;

	public ReceptionistProfileController(UserRepository userRepository, ReceptionistRepository receptionistRepository) {

		this.userRepository = userRepository;
		this.receptionistRepository = receptionistRepository;
	}

	// Get logged-in receptionist
	private Receptionist getLoggedInReceptionist(Principal principal) {

		AppUser user = userRepository.findByUsername(principal.getName())
				.orElseThrow(() -> new RuntimeException("User account not found"));

		return receptionistRepository.findByUser(user)
				.orElseThrow(() -> new RuntimeException("Receptionist profile not found"));
	}

	// View receptionist profile
	@GetMapping
	public String viewProfile(Principal principal, Model model) {

		Receptionist receptionist = getLoggedInReceptionist(principal);

		model.addAttribute("receptionist", receptionist);

		return "receptionist-profile";
	}

	// Show edit profile page
	@GetMapping("/edit")
	public String editProfile(Principal principal, Model model) {

		Receptionist receptionist = getLoggedInReceptionist(principal);

		model.addAttribute("receptionist", receptionist);

		return "edit-receptionist-profile";
	}

	// Update receptionist profile
	@PostMapping("/update")
	public String updateProfile(Principal principal, @RequestParam String receptionistName, @RequestParam String email,
			@RequestParam String phone, @RequestParam String shift, @RequestParam String address,
			RedirectAttributes redirectAttributes) {

		Receptionist receptionist = getLoggedInReceptionist(principal);

		if (receptionistName.trim().isEmpty() || email.trim().isEmpty()) {

			redirectAttributes.addFlashAttribute("errorMessage", "Name and email are required.");

			return "redirect:/receptionist/profile/edit";
		}

		var existingReceptionist = receptionistRepository.findByEmail(email.trim());

		if (existingReceptionist.isPresent() && !existingReceptionist.get().getId().equals(receptionist.getId())) {

			redirectAttributes.addFlashAttribute("errorMessage", "This email is already registered.");

			return "redirect:/receptionist/profile/edit";
		}

		receptionist.setReceptionistName(receptionistName.trim());
		receptionist.setEmail(email.trim());
		receptionist.setPhone(phone.trim());
		receptionist.setShift(shift.trim());
		receptionist.setAddress(address.trim());

		receptionistRepository.save(receptionist);

		redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");

		return "redirect:/receptionist/profile";
	}
}
