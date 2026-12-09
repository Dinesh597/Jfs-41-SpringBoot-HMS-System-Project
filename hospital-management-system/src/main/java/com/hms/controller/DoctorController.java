
package com.hms.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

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

	// Display doctors with search and pagination
	@GetMapping
	public String viewDoctors(@RequestParam(defaultValue = "") String keyword,
			@RequestParam(defaultValue = "0") int page, Model model) {

		int pageSize = 5;

		List<Doctor> allDoctors;

		if (keyword == null || keyword.trim().isEmpty()) {

			allDoctors = doctorRepository.findAll();

		} else {

			String searchKeyword = keyword.trim().toLowerCase(Locale.ROOT);

			Map<Long, Doctor> results = new LinkedHashMap<>();

			List<Doctor> nameResults = doctorRepository.findByDoctorNameContainingIgnoreCase(keyword.trim());

			List<Doctor> specializationResults = doctorRepository
					.findBySpecializationContainingIgnoreCase(keyword.trim());

			for (Doctor doctor : nameResults) {
				results.put(doctor.getId(), doctor);
			}

			for (Doctor doctor : specializationResults) {
				results.put(doctor.getId(), doctor);
			}

			allDoctors = List.copyOf(results.values());
		}

		int totalItems = allDoctors.size();

		int totalPages = (int) Math.ceil((double) totalItems / pageSize);

		int currentPage = Math.max(page, 0);

		if (totalPages > 0 && currentPage >= totalPages) {
			currentPage = totalPages - 1;
		}

		Pageable pageable = PageRequest.of(currentPage, pageSize);

		int start = (int) pageable.getOffset();

		int end = Math.min(start + pageSize, totalItems);

		List<Doctor> pageContent = allDoctors.subList(start, end);

		Page<Doctor> doctors = new PageImpl<>(pageContent, pageable, totalItems);

		model.addAttribute("doctors", doctors);
		model.addAttribute("doctor", new Doctor());
		model.addAttribute("keyword", keyword);
		model.addAttribute("currentPage", currentPage);
		model.addAttribute("totalPages", totalPages);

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
