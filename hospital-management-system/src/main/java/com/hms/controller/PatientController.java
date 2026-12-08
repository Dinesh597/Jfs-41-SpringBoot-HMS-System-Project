
package com.hms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.Patient;
import com.hms.repository.PatientRepository;

@Controller
@RequestMapping("/admin/patients")
public class PatientController {

	private final PatientRepository patientRepository;

	public PatientController(PatientRepository patientRepository) {
		this.patientRepository = patientRepository;
	}

	// View all patients
	@GetMapping
	public String viewPatients(Model model) {
		model.addAttribute("patients", patientRepository.findAll());
		return "admin-patients";
	}

	// Save patient
	@PostMapping("/save")
	public String savePatient(@ModelAttribute Patient patient, RedirectAttributes redirectAttributes) {

		if (patient.getEmail() != null && !patient.getEmail().isBlank()
				&& patientRepository.findByEmail(patient.getEmail()).isPresent()) {

			redirectAttributes.addFlashAttribute("error", "Patient email already exists!");

			return "redirect:/admin/patients";
		}

		patientRepository.save(patient);

		redirectAttributes.addFlashAttribute("success", "Patient added successfully!");

		return "redirect:/admin/patients";
	}

	// Edit patient
	@GetMapping("/edit/{id}")
	public String editPatient(@PathVariable Long id, Model model) {

		Patient patient = patientRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Invalid patient ID: " + id));

		model.addAttribute("patient", patient);

		return "edit-patient";
	}

	// Update patient
	@PostMapping("/update/{id}")
	public String updatePatient(@PathVariable Long id, @ModelAttribute Patient updatedPatient,
			RedirectAttributes redirectAttributes) {

		Patient patient = patientRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Invalid patient ID: " + id));

		var existingPatient = patientRepository.findByEmail(updatedPatient.getEmail());

		if (existingPatient.isPresent() && !existingPatient.get().getId().equals(id)) {

			redirectAttributes.addFlashAttribute("error", "Email already belongs to another patient!");

			return "redirect:/admin/patients";
		}

		patient.setPatientName(updatedPatient.getPatientName());
		patient.setAge(updatedPatient.getAge());
		patient.setGender(updatedPatient.getGender());
		patient.setEmail(updatedPatient.getEmail());
		patient.setPhone(updatedPatient.getPhone());
		patient.setAddress(updatedPatient.getAddress());

		patientRepository.save(patient);

		redirectAttributes.addFlashAttribute("success", "Patient updated successfully!");

		return "redirect:/admin/patients";
	}

	// Delete patient
	@GetMapping("/delete/{id}")
	public String deletePatient(@PathVariable Long id, RedirectAttributes redirectAttributes) {

		patientRepository.deleteById(id);

		redirectAttributes.addFlashAttribute("success", "Patient deleted successfully!");

		return "redirect:/admin/patients";
	}
}
