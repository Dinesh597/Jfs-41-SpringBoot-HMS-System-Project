
package com.hms.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.AppUser;
import com.hms.entity.Appointment;
import com.hms.entity.Doctor;
import com.hms.entity.Prescription;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.PrescriptionRepository;
import com.hms.repository.UserRepository;

@Controller
@RequestMapping("/doctor/prescriptions")
public class DoctorPrescriptionController {

    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public DoctorPrescriptionController(
            AppointmentRepository appointmentRepository,
            PrescriptionRepository prescriptionRepository,
            DoctorRepository doctorRepository,
            UserRepository userRepository) {

        this.appointmentRepository = appointmentRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    private Doctor getLoggedInDoctor(Principal principal) {

        AppUser user = userRepository.findByUsername(principal.getName())
                .orElse(null);

        if (user == null) {
            return null;
        }

        return doctorRepository.findByUser(user).orElse(null);
    }

    // View prescriptions and approved appointments
    @GetMapping
    public String viewPrescriptions(Principal principal, Model model) {

        Doctor doctor = getLoggedInDoctor(principal);

        if (doctor == null) {
            model.addAttribute("errorMessage",
                    "Doctor profile not found. Contact administrator.");
            model.addAttribute("appointments", List.of());
            model.addAttribute("prescriptions", List.of());
            return "doctor-prescriptions";
        }

        List<Appointment> appointments =
                appointmentRepository.findByDoctorNameIgnoreCaseAndStatus(
                        doctor.getDoctorName(), "APPROVED");

        List<Prescription> prescriptions =
                prescriptionRepository.findByDoctorNameIgnoreCase(
                        doctor.getDoctorName());

        model.addAttribute("doctor", doctor);
        model.addAttribute("appointments", appointments);
        model.addAttribute("prescriptions", prescriptions);
        model.addAttribute("totalPrescriptions", prescriptions.size());

        return "doctor-prescriptions";
    }

    // Create a prescription
    @PostMapping("/add")
    public String addPrescription(
            @RequestParam Long appointmentId,
            @RequestParam String medicineName,
            @RequestParam String dosage,
            @RequestParam String frequency,
            @RequestParam String duration,
            @RequestParam(required = false) String instructions,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Doctor doctor = getLoggedInDoctor(principal);

        if (doctor == null) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Doctor profile not found.");
            return "redirect:/doctor/prescriptions";
        }

        Appointment appointment =
                appointmentRepository.findById(appointmentId).orElse(null);

        // Verify appointment belongs to this doctor
        if (appointment == null ||
                appointment.getDoctorName() == null ||
                !appointment.getDoctorName().equalsIgnoreCase(
                        doctor.getDoctorName())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Appointment not found or access denied.");

            return "redirect:/doctor/prescriptions";
        }

        // Only approved appointments can receive prescriptions
        if (!"APPROVED".equalsIgnoreCase(appointment.getStatus())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Prescriptions can only be created for approved appointments.");

            return "redirect:/doctor/prescriptions";
        }

        // Validate required fields
        if (medicineName == null || medicineName.isBlank()
                || dosage == null || dosage.isBlank()
                || frequency == null || frequency.isBlank()
                || duration == null || duration.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Please fill in all required prescription fields.");

            return "redirect:/doctor/prescriptions";
        }

        Prescription prescription = new Prescription();

        prescription.setDoctorName(doctor.getDoctorName());
        prescription.setPatientName(appointment.getPatientName());
        prescription.setMedicineName(medicineName.trim());
        prescription.setDosage(dosage.trim());
        prescription.setFrequency(frequency.trim());
        prescription.setDuration(duration.trim());
        prescription.setInstructions(instructions);
        prescription.setPrescribedDate(LocalDate.now());
        prescription.setAppointment(appointment);

        prescriptionRepository.save(prescription);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Prescription created successfully!");

        return "redirect:/doctor/prescriptions";
    }
}
