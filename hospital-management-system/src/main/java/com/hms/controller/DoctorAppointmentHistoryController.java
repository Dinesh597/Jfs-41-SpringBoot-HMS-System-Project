
package com.hms.controller;

import java.security.Principal;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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
	public String viewAppointmentHistory(Principal principal, Model model, RedirectAttributes redirectAttributes) {

		AppUser user = userRepository.findByUsername(principal.getName()).orElse(null);

		if (user == null) {
			return "redirect:/doctor/dashboard";
		}

		Doctor doctor = doctorRepository.findByUser(user).orElse(null);

		if (doctor == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Doctor profile not found. Contact administrator.");

			return "redirect:/doctor/dashboard";
		}

		// Retrieve approved and cancelled appointments
		List<Appointment> history = appointmentRepository.findByDoctorNameIgnoreCaseAndStatusIn(doctor.getDoctorName(),
				Arrays.asList("APPROVED", "CANCELLED"));

		model.addAttribute("doctor", doctor);
		model.addAttribute("history", history);
		model.addAttribute("totalHistory", history.size());

		model.addAttribute("approvedCount",
				history.stream().filter(a -> "APPROVED".equalsIgnoreCase(a.getStatus())).count());

		model.addAttribute("cancelledCount",
				history.stream().filter(a -> "CANCELLED".equalsIgnoreCase(a.getStatus())).count());

		return "doctor-appointment-history";
	}
}
