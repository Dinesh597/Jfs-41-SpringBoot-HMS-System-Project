
package com.hms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.repository.DoctorRepository;
import com.hms.repository.ReceptionistRepository;
import com.hms.repository.PatientRepository;
import com.hms.service.AccountManagementService;

@Controller
@RequestMapping("/admin/accounts")
public class AccountManagementController {

	private final AccountManagementService accountService;
	private final DoctorRepository doctorRepository;
	private final ReceptionistRepository receptionistRepository;
	private final PatientRepository patientRepository;

	public AccountManagementController(AccountManagementService accountService, DoctorRepository doctorRepository,
			ReceptionistRepository receptionistRepository, PatientRepository patientRepository) {

		this.accountService = accountService;
		this.doctorRepository = doctorRepository;
		this.receptionistRepository = receptionistRepository;
		this.patientRepository = patientRepository;
	}

	@GetMapping
	public String viewAccounts(Model model) {

		model.addAttribute("doctors", doctorRepository.findAll());

		model.addAttribute("receptionists", receptionistRepository.findAll());

		model.addAttribute("patients", patientRepository.findAll());

		return "admin-accounts";
	}

	// Create Doctor Account
	@PostMapping("/doctor/create")
	public String createDoctorAccount(@RequestParam Long doctorId, @RequestParam String username,
			@RequestParam String password, RedirectAttributes redirectAttributes) {

		try {
			accountService.createDoctorAccount(doctorId, username.trim(), password);

			redirectAttributes.addFlashAttribute("success", "Doctor login account created successfully!");

		} catch (IllegalArgumentException e) {

			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/admin/accounts";
	}

	// Create Receptionist Account
	@PostMapping("/receptionist/create")
	public String createReceptionistAccount(@RequestParam Long receptionistId, @RequestParam String username,
			@RequestParam String password, RedirectAttributes redirectAttributes) {

		try {
			accountService.createReceptionistAccount(receptionistId, username.trim(), password);

			redirectAttributes.addFlashAttribute("success", "Receptionist login account created successfully!");

		} catch (IllegalArgumentException e) {

			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/admin/accounts";
	}

	// Create Patient Account
	@PostMapping("/patient/create")
	public String createPatientAccount(@RequestParam Long patientId, @RequestParam String username,
			@RequestParam String password, RedirectAttributes redirectAttributes) {

		try {
			accountService.createPatientAccount(patientId, username.trim(), password);

			redirectAttributes.addFlashAttribute("success", "Patient login account created successfully!");

		} catch (IllegalArgumentException e) {

			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/admin/accounts";
	}
}
