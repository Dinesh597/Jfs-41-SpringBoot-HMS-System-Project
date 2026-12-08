
package com.hms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hms.entity.Appointment;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

	// Search appointments by patient name
	List<Appointment> findByPatientNameContainingIgnoreCase(String patientName);

	// Search appointments by doctor name
	List<Appointment> findByDoctorNameContainingIgnoreCase(String doctorName);

	// Find appointments by exact doctor name
	List<Appointment> findByDoctorNameIgnoreCase(String doctorName);

	// Find appointments by status
	List<Appointment> findByStatus(String status);

	// Count appointments by status
	long countByStatus(String status);

	// Find appointments by doctor name and status
	List<Appointment> findByDoctorNameIgnoreCaseAndStatus(String doctorName, String status);

	// Find appointments by doctor name and multiple statuses
	List<Appointment> findByDoctorNameIgnoreCaseAndStatusIn(String doctorName, List<String> statuses);
}
