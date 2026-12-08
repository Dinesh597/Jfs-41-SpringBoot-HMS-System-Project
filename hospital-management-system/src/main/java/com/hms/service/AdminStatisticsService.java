
package com.hms.service;

import org.springframework.stereotype.Service;

import com.hms.repository.DoctorRepository;
import com.hms.repository.PatientRepository;
import com.hms.repository.ReceptionistRepository;
import com.hms.repository.AppointmentRepository;

@Service
public class AdminStatisticsService {

	private final DoctorRepository doctorRepository;
	private final PatientRepository patientRepository;
	private final ReceptionistRepository receptionistRepository;
	private final AppointmentRepository appointmentRepository;

	public AdminStatisticsService(DoctorRepository doctorRepository, PatientRepository patientRepository,
			ReceptionistRepository receptionistRepository, AppointmentRepository appointmentRepository) {

		this.doctorRepository = doctorRepository;
		this.patientRepository = patientRepository;
		this.receptionistRepository = receptionistRepository;
		this.appointmentRepository = appointmentRepository;
	}

	// Total doctors
	public long getTotalDoctors() {
		return doctorRepository.count();
	}

	// Total patients
	public long getTotalPatients() {
		return patientRepository.count();
	}

	// Total receptionists
	public long getTotalReceptionists() {
		return receptionistRepository.count();
	}

	// Total appointments
	public long getTotalAppointments() {
		return appointmentRepository.count();
	}

	// Pending appointments
	public long getPendingAppointments() {
		return appointmentRepository.countByStatus("PENDING");
	}

	// Approved appointments
	public long getApprovedAppointments() {
		return appointmentRepository.countByStatus("APPROVED");
	}

	// Cancelled appointments
	public long getCancelledAppointments() {
		return appointmentRepository.countByStatus("CANCELLED");
	}
}
