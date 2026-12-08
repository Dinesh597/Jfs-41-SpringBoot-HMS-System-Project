
package com.hms.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hms.entity.AppUser;
import com.hms.entity.Doctor;
import com.hms.entity.Receptionist;
import com.hms.entity.Patient;

import com.hms.repository.UserRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.ReceptionistRepository;
import com.hms.repository.PatientRepository;

@Service
public class AccountManagementService {

	private final UserRepository userRepository;
	private final DoctorRepository doctorRepository;
	private final ReceptionistRepository receptionistRepository;
	private final PatientRepository patientRepository;
	private final PasswordEncoder passwordEncoder;

	public AccountManagementService(UserRepository userRepository, DoctorRepository doctorRepository,
			ReceptionistRepository receptionistRepository, PatientRepository patientRepository,
			PasswordEncoder passwordEncoder) {

		this.userRepository = userRepository;
		this.doctorRepository = doctorRepository;
		this.receptionistRepository = receptionistRepository;
		this.patientRepository = patientRepository;
		this.passwordEncoder = passwordEncoder;
	}

	// Create Doctor Login Account
	@Transactional
	public void createDoctorAccount(Long doctorId, String username, String password) {

		Doctor doctor = doctorRepository.findById(doctorId)
				.orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

		if (doctor.getUser() != null) {
			throw new IllegalArgumentException("This doctor already has a login account");
		}

		if (userRepository.existsByUsername(username)) {
			throw new IllegalArgumentException("Username already exists");
		}

		AppUser user = new AppUser(doctor.getDoctorName(), username, passwordEncoder.encode(password), "DOCTOR");

		userRepository.save(user);
		doctor.setUser(user);
		doctorRepository.save(doctor);
	}

	// Create Receptionist Login Account
	@Transactional
	public void createReceptionistAccount(Long receptionistId, String username, String password) {

		Receptionist receptionist = receptionistRepository.findById(receptionistId)
				.orElseThrow(() -> new IllegalArgumentException("Receptionist not found"));

		if (receptionist.getUser() != null) {
			throw new IllegalArgumentException("This receptionist already has a login account");
		}

		if (userRepository.existsByUsername(username)) {
			throw new IllegalArgumentException("Username already exists");
		}

		AppUser user = new AppUser(receptionist.getReceptionistName(), username, passwordEncoder.encode(password),
				"RECEPTIONIST");

		userRepository.save(user);
		receptionist.setUser(user);
		receptionistRepository.save(receptionist);
	}

	// Create Patient Login Account
	@Transactional
	public void createPatientAccount(Long patientId, String username, String password) {

		Patient patient = patientRepository.findById(patientId)
				.orElseThrow(() -> new IllegalArgumentException("Patient not found"));

		if (patient.getUser() != null) {
			throw new IllegalArgumentException("This patient already has a login account");
		}

		if (userRepository.existsByUsername(username)) {
			throw new IllegalArgumentException("Username already exists");
		}

		AppUser user = new AppUser(patient.getPatientName(), username, passwordEncoder.encode(password), "PATIENT");

		userRepository.save(user);
		patient.setUser(user);
		patientRepository.save(patient);
	}
}
