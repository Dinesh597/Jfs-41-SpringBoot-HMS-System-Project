
package com.hms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.Receptionist;
import com.hms.repository.ReceptionistRepository;

@Controller
@RequestMapping("/admin/receptionists")
public class ReceptionistController {

	private final ReceptionistRepository receptionistRepository;

	public ReceptionistController(ReceptionistRepository receptionistRepository) {
		this.receptionistRepository = receptionistRepository;
	}

	// View all receptionists
	@GetMapping
	public String viewReceptionists(Model model) {

		model.addAttribute("receptionists", receptionistRepository.findAll());

		return "admin-receptionists";
	}

	// Add receptionist
	@PostMapping("/save")
	public String saveReceptionist(@ModelAttribute Receptionist receptionist, RedirectAttributes redirectAttributes) {

		if (receptionist.getEmail() != null && !receptionist.getEmail().isBlank()
				&& receptionistRepository.findByEmail(receptionist.getEmail()).isPresent()) {

			redirectAttributes.addFlashAttribute("error", "Receptionist email already exists!");

			return "redirect:/admin/receptionists";
		}

		receptionistRepository.save(receptionist);

		redirectAttributes.addFlashAttribute("success", "Receptionist added successfully!");

		return "redirect:/admin/receptionists";
	}

	// Edit receptionist
	@GetMapping("/edit/{id}")
	public String editReceptionist(@PathVariable Long id, Model model) {

		Receptionist receptionist = receptionistRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Invalid receptionist ID: " + id));

		model.addAttribute("receptionist", receptionist);

		return "edit-receptionist";
	}

	// Update receptionist
	@PostMapping("/update/{id}")
	public String updateReceptionist(@PathVariable Long id, @ModelAttribute Receptionist updatedReceptionist,
			RedirectAttributes redirectAttributes) {

		Receptionist receptionist = receptionistRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Invalid receptionist ID: " + id));

		if (updatedReceptionist.getEmail() != null && !updatedReceptionist.getEmail().isBlank()) {

			var existing = receptionistRepository.findByEmail(updatedReceptionist.getEmail());

			if (existing.isPresent() && !existing.get().getId().equals(id)) {

				redirectAttributes.addFlashAttribute("error", "Email already belongs to another receptionist!");

				return "redirect:/admin/receptionists";
			}
		}

		receptionist.setReceptionistName(updatedReceptionist.getReceptionistName());

		receptionist.setEmail(updatedReceptionist.getEmail());
		receptionist.setPhone(updatedReceptionist.getPhone());
		receptionist.setShift(updatedReceptionist.getShift());
		receptionist.setAddress(updatedReceptionist.getAddress());

		receptionistRepository.save(receptionist);

		redirectAttributes.addFlashAttribute("success", "Receptionist updated successfully!");

		return "redirect:/admin/receptionists";
	}

	// Delete receptionist
	@PostMapping("/delete/{id}")
	public String deleteReceptionist(@PathVariable Long id, RedirectAttributes redirectAttributes) {

		if (!receptionistRepository.existsById(id)) {
			redirectAttributes.addFlashAttribute("error", "Receptionist not found!");
			return "redirect:/admin/receptionists";
		}

		receptionistRepository.deleteById(id);

		redirectAttributes.addFlashAttribute("success", "Receptionist deleted successfully!");

		return "redirect:/admin/receptionists";
	}
}
