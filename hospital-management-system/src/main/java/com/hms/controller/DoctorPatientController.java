
package com.hms.controller;

import java.security.Principal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.hms.entity.AppUser;
import com.hms.entity.Appointment;
import com.hms.entity.Doctor;
import com.hms.entity.Patient;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.PatientRepository;
import com.hms.repository.UserRepository;

@Controller
@RequestMapping("/doctor/patients")
public class DoctorPatientController {

	private final AppointmentRepository appointmentRepository;
	private final DoctorRepository doctorRepository;
	private final PatientRepository patientRepository;
	private final UserRepository userRepository;

	public DoctorPatientController(AppointmentRepository appointmentRepository, DoctorRepository doctorRepository,
			PatientRepository patientRepository, UserRepository userRepository) {

		this.appointmentRepository = appointmentRepository;
		this.doctorRepository = doctorRepository;
		this.patientRepository = patientRepository;
		this.userRepository = userRepository;
	}

	@GetMapping
	public String viewPatients(Principal principal, Model model) {

		AppUser user = userRepository.findByUsername(principal.getName()).orElse(null);

		if (user == null) {
			return "redirect:/doctor/dashboard";
		}

		Doctor doctor = doctorRepository.findByUser(user).orElse(null);

		if (doctor == null) {
			model.addAttribute("errorMessage", "Doctor profile not found. Contact administrator.");
			model.addAttribute("patients", List.of());
			return "doctor-patients";
		}

		// Get approved appointments assigned to this doctor
		List<Appointment> appointments = appointmentRepository
				.findByDoctorNameIgnoreCaseAndStatus(doctor.getDoctorName(), "APPROVED");

		// Collect patient names from approved appointments
		Set<String> patientNames = appointments.stream().map(Appointment::getPatientName).filter(name -> name != null)
				.map(String::trim).collect(Collectors.toSet());

		// Get matching patient records
		List<Patient> patients = patientRepository.findAll().stream()
				.filter(patient -> patient.getPatientName() != null)
				.filter(patient -> patientNames.contains(patient.getPatientName().trim())).collect(Collectors.toList());

		model.addAttribute("doctor", doctor);
		model.addAttribute("patients", patients);
		model.addAttribute("totalPatients", patients.size());

		return "doctor-patients";
	}
}

