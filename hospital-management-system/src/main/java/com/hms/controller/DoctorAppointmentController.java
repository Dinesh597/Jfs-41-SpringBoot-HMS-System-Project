
package com.hms.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.AppUser;
import com.hms.entity.Appointment;
import com.hms.entity.Doctor;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.UserRepository;

@Controller
@RequestMapping("/doctor/appointments")
public class DoctorAppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public DoctorAppointmentController(
            AppointmentRepository appointmentRepository,
            DoctorRepository doctorRepository,
            UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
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

    @GetMapping
    public String viewAppointments(Principal principal, Model model) {

        Doctor doctor = getLoggedInDoctor(principal);

        if (doctor == null) {
            model.addAttribute("errorMessage",
                    "Doctor profile not found. Contact administrator.");
            model.addAttribute("appointments", List.of());
            return "doctor-appointments";
        }

        List<Appointment> appointments =
                appointmentRepository.findByDoctorNameIgnoreCase(
                        doctor.getDoctorName());

        model.addAttribute("doctor", doctor);
        model.addAttribute("appointments", appointments);
        model.addAttribute("totalAppointments", appointments.size());

        model.addAttribute("pendingAppointments",
                appointments.stream()
                        .filter(a -> "PENDING".equalsIgnoreCase(a.getStatus()))
                        .count());

        model.addAttribute("approvedAppointments",
                appointments.stream()
                        .filter(a -> "APPROVED".equalsIgnoreCase(a.getStatus()))
                        .count());

        model.addAttribute("cancelledAppointments",
                appointments.stream()
                        .filter(a -> "CANCELLED".equalsIgnoreCase(a.getStatus()))
                        .count());

        return "doctor-appointments";
    }

    @PostMapping("/status/{id}")
    public String updateAppointmentStatus(
            @PathVariable Long id,
            @RequestParam String status,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Doctor doctor = getLoggedInDoctor(principal);

        if (doctor == null) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Doctor profile not found.");
            return "redirect:/doctor/appointments";
        }

        Appointment appointment =
                appointmentRepository.findById(id).orElse(null);

        if (appointment == null ||
                !appointment.getDoctorName().equalsIgnoreCase(
                        doctor.getDoctorName())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Appointment not found or access denied.");
            return "redirect:/doctor/appointments";
        }

        if (!"PENDING".equalsIgnoreCase(appointment.getStatus())) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Only pending appointments can be updated.");
            return "redirect:/doctor/appointments";
        }

        if (!"APPROVED".equals(status) && !"CANCELLED".equals(status)) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Invalid appointment status.");
            return "redirect:/doctor/appointments";
        }

        appointment.setStatus(status);
        appointmentRepository.save(appointment);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Appointment " + status.toLowerCase() + " successfully!");

        return "redirect:/doctor/appointments";
    }
}
