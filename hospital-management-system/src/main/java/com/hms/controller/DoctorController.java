
package com.hms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.Doctor;
import com.hms.repository.DoctorRepository;

@Controller
@RequestMapping("/admin/doctors")
public class DoctorController {

	private final DoctorRepository doctorRepository;

	public DoctorController(DoctorRepository doctorRepository) {
		this.doctorRepository = doctorRepository;
	}

	// Display all doctors
	@GetMapping
	public String viewDoctors(Model model) {

		model.addAttribute("doctors", doctorRepository.findAll());
		model.addAttribute("doctor", new Doctor());

		return "admin-doctors";
	}

	// Add a new doctor
	@PostMapping("/add")
	public String addDoctor(@ModelAttribute Doctor doctor, RedirectAttributes redirectAttributes) {

		if (doctorRepository.findByEmail(doctor.getEmail()).isPresent()) {
			redirectAttributes.addFlashAttribute("errorMessage", "Email already exists!");
			return "redirect:/admin/doctors";
		}

		doctorRepository.save(doctor);

		redirectAttributes.addFlashAttribute("successMessage", "Doctor added successfully!");

		return "redirect:/admin/doctors";
	}

	// Display doctor edit page
	@GetMapping("/edit/{id}")
	public String editDoctor(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {

		Doctor doctor = doctorRepository.findById(id).orElse(null);

		if (doctor == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Doctor not found!");
			return "redirect:/admin/doctors";
		}

		model.addAttribute("doctor", doctor);

		return "edit-doctor";
	}

	// Update doctor details
	@PostMapping("/update/{id}")
	public String updateDoctor(@PathVariable Long id, @ModelAttribute Doctor updatedDoctor,
			RedirectAttributes redirectAttributes) {

		Doctor doctor = doctorRepository.findById(id).orElse(null);

		if (doctor == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Doctor not found!");
			return "redirect:/admin/doctors";
		}

		doctor.setDoctorName(updatedDoctor.getDoctorName());
		doctor.setSpecialization(updatedDoctor.getSpecialization());
		doctor.setQualification(updatedDoctor.getQualification());
		doctor.setExperienceYears(updatedDoctor.getExperienceYears());
		doctor.setPhone(updatedDoctor.getPhone());
		doctor.setEmail(updatedDoctor.getEmail());

		doctorRepository.save(doctor);

		redirectAttributes.addFlashAttribute("successMessage", "Doctor updated successfully!");

		return "redirect:/admin/doctors";
	}

	// Delete doctor
	@PostMapping("/delete/{id}")
	public String deleteDoctor(@PathVariable Long id, RedirectAttributes redirectAttributes) {

		if (!doctorRepository.existsById(id)) {
			redirectAttributes.addFlashAttribute("errorMessage", "Doctor not found!");
			return "redirect:/admin/doctors";
		}

		doctorRepository.deleteById(id);

		redirectAttributes.addFlashAttribute("successMessage", "Doctor deleted successfully!");

		return "redirect:/admin/doctors";
	}
}
