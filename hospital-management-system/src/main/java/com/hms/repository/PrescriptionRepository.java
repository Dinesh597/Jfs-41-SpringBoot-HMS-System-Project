
package com.hms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hms.entity.Prescription;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

	// Find prescriptions by doctor name
	List<Prescription> findByDoctorNameIgnoreCase(String doctorName);

	// Find prescriptions by patient name
	List<Prescription> findByPatientNameIgnoreCase(String patientName);

	// Find prescriptions by appointment ID
	List<Prescription> findByAppointment_Id(Long appointmentId);

	// Find prescriptions by doctor name and patient name
	List<Prescription> findByDoctorNameIgnoreCaseAndPatientNameIgnoreCase(String doctorName, String patientName);

	// Find patient prescriptions ordered by latest date
	List<Prescription> findByPatientNameIgnoreCaseOrderByPrescribedDateDesc(String patientName);
}
