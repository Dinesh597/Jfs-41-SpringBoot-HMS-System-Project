
package com.hms.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.Appointment;
import com.hms.repository.AppointmentRepository;

@Controller
@RequestMapping("/admin/appointments")
public class AppointmentController {

	private final AppointmentRepository appointmentRepository;

	public AppointmentController(AppointmentRepository appointmentRepository) {
		this.appointmentRepository = appointmentRepository;
	}

	// Display all appointments
	@GetMapping
	public String viewAppointments(Model model) {

		List<Appointment> appointments = appointmentRepository.findAll();

		model.addAttribute("appointments", appointments);
		model.addAttribute("appointment", new Appointment());

		return "admin-appointments";
	}

	// Add a new appointment
	@PostMapping("/add")
	public String addAppointment(@ModelAttribute Appointment appointment, RedirectAttributes redirectAttributes) {

		appointment.setStatus("PENDING");

		appointmentRepository.save(appointment);

		redirectAttributes.addFlashAttribute("successMessage", "Appointment added successfully!");

		return "redirect:/admin/appointments";
	}

	// Show edit form with existing appointment details
	@GetMapping("/edit/{id}")
	public String editAppointment(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {

		Appointment appointment = appointmentRepository.findById(id).orElse(null);

		if (appointment == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Appointment not found!");
			return "redirect:/admin/appointments";
		}

		model.addAttribute("appointment", appointment);
		return "edit-appointment";
	}

	// Update appointment
	@PostMapping("/update/{id}")
	public String updateAppointment(@PathVariable Long id, @ModelAttribute Appointment updatedAppointment,
			RedirectAttributes redirectAttributes) {

		Appointment appointment = appointmentRepository.findById(id).orElse(null);

		if (appointment == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Appointment not found!");
			return "redirect:/admin/appointments";
		}

		appointment.setPatientName(updatedAppointment.getPatientName());
		appointment.setDoctorName(updatedAppointment.getDoctorName());
		appointment.setAppointmentDate(updatedAppointment.getAppointmentDate());
		appointment.setAppointmentTime(updatedAppointment.getAppointmentTime());
		appointment.setReason(updatedAppointment.getReason());

		appointmentRepository.save(appointment);

		redirectAttributes.addFlashAttribute("successMessage", "Appointment updated successfully!");

		return "redirect:/admin/appointments";
	}

	// Update appointment status
	@PostMapping("/status/{id}")
	public String updateStatus(@PathVariable Long id, @RequestParam String status,
			RedirectAttributes redirectAttributes) {

		if (!List.of("PENDING", "APPROVED", "CANCELLED").contains(status)) {
			redirectAttributes.addFlashAttribute("errorMessage", "Invalid appointment status!");
			return "redirect:/admin/appointments";
		}

		Appointment appointment = appointmentRepository.findById(id).orElse(null);

		if (appointment == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Appointment not found!");
			return "redirect:/admin/appointments";
		}

		appointment.setStatus(status);
		appointmentRepository.save(appointment);

		redirectAttributes.addFlashAttribute("successMessage", "Appointment status updated successfully!");

		return "redirect:/admin/appointments";
	}

	// Delete appointment
	@PostMapping("/delete/{id}")
	public String deleteAppointment(@PathVariable Long id, RedirectAttributes redirectAttributes) {

		if (!appointmentRepository.existsById(id)) {
			redirectAttributes.addFlashAttribute("errorMessage", "Appointment not found!");
			return "redirect:/admin/appointments";
		}

		appointmentRepository.deleteById(id);

		redirectAttributes.addFlashAttribute("successMessage", "Appointment deleted successfully!");

		return "redirect:/admin/appointments";
	}
}
