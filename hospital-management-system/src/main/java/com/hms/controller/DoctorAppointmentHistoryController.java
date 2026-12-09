
package com.hms.controller;

import java.security.Principal;
import java.util.Arrays;
import java.util.List;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.AppUser;
import com.hms.entity.Appointment;
import com.hms.entity.Doctor;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.UserRepository;

@Controller
@RequestMapping("/doctor/appointment-history")
public class DoctorAppointmentHistoryController {

	private final AppointmentRepository appointmentRepository;
	private final DoctorRepository doctorRepository;
	private final UserRepository userRepository;

	public DoctorAppointmentHistoryController(AppointmentRepository appointmentRepository,
			DoctorRepository doctorRepository, UserRepository userRepository) {

		this.appointmentRepository = appointmentRepository;
		this.doctorRepository = doctorRepository;
		this.userRepository = userRepository;
	}

	@GetMapping
	public String viewAppointmentHistory(Principal principal, @RequestParam(defaultValue = "") String keyword,
			@RequestParam(defaultValue = "0") int page, Model model, RedirectAttributes redirectAttributes) {

		AppUser user = userRepository.findByUsername(principal.getName()).orElse(null);

		if (user == null) {
			return "redirect:/doctor/dashboard";
		}

		Doctor doctor = doctorRepository.findByUser(user).orElse(null);

		if (doctor == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Doctor profile not found. Contact administrator.");

			return "redirect:/doctor/dashboard";
		}

		// Retrieve all approved and cancelled appointments
		List<Appointment> allHistory = appointmentRepository
				.findByDoctorNameIgnoreCaseAndStatusIn(doctor.getDoctorName(), Arrays.asList("APPROVED", "CANCELLED"));

		// Calculate statistics using all history records
		long approvedCount = allHistory.stream().filter(a -> "APPROVED".equalsIgnoreCase(a.getStatus())).count();

		long cancelledCount = allHistory.stream().filter(a -> "CANCELLED".equalsIgnoreCase(a.getStatus())).count();

		// Search by patient name
		List<Appointment> filteredHistory = allHistory.stream()
				.filter(a -> keyword == null || keyword.trim().isEmpty()
						|| (a.getPatientName() != null
								&& a.getPatientName().toLowerCase().contains(keyword.trim().toLowerCase())))
				.collect(Collectors.toList());

		// Pagination: 5 records per page
		int pageSize = 5;
		int totalItems = filteredHistory.size();

		int totalPages = (int) Math.ceil((double) totalItems / pageSize);

		int currentPage = Math.max(page, 0);

		if (totalPages > 0 && currentPage >= totalPages) {
			currentPage = totalPages - 1;
		}

		Pageable pageable = PageRequest.of(currentPage, pageSize);

		int start = (int) pageable.getOffset();
		int end = Math.min(start + pageSize, totalItems);

		List<Appointment> pageContent = filteredHistory.subList(start, end);

		Page<Appointment> history = new PageImpl<>(pageContent, pageable, totalItems);

		model.addAttribute("doctor", doctor);
		model.addAttribute("history", history);
		model.addAttribute("keyword", keyword);

		model.addAttribute("totalHistory", allHistory.size());
		model.addAttribute("approvedCount", approvedCount);
		model.addAttribute("cancelledCount", cancelledCount);

		model.addAttribute("currentPage", currentPage);
		model.addAttribute("totalPages", totalPages);

		return "doctor-appointment-history";
	}
}
