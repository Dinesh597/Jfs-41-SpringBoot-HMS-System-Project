
package com.hms.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.hms.entity.AppUser;
import com.hms.entity.Patient;
import com.hms.entity.Prescription;
import com.hms.repository.PatientRepository;
import com.hms.repository.PrescriptionRepository;
import com.hms.repository.UserRepository;

@Controller
@RequestMapping("/patient/records")
public class PatientMedicalRecordController {

	private final PrescriptionRepository prescriptionRepository;
	private final PatientRepository patientRepository;
	private final UserRepository userRepository;

	public PatientMedicalRecordController(PrescriptionRepository prescriptionRepository,
			PatientRepository patientRepository, UserRepository userRepository) {

		this.prescriptionRepository = prescriptionRepository;
		this.patientRepository = patientRepository;
		this.userRepository = userRepository;
	}

	@GetMapping
	public String viewMedicalRecords(Principal principal, Model model) {

		AppUser user = userRepository.findByUsername(principal.getName()).orElse(null);

		if (user == null) {
			return "redirect:/login";
		}

		Patient patient = patientRepository.findByUser(user).orElse(null);

		if (patient == null) {
			model.addAttribute("errorMessage", "Patient profile not found.");

			model.addAttribute("prescriptions", List.of());

			return "patient-records";
		}

		List<Prescription> prescriptions = prescriptionRepository
				.findByPatientNameIgnoreCaseOrderByPrescribedDateDesc(patient.getPatientName());

		model.addAttribute("prescriptions", prescriptions);
		model.addAttribute("patientName", patient.getPatientName());

		return "patient-records";
	}
}
