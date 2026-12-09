
package com.hms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hms.entity.Appointment;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientNameContainingIgnoreCase(String patientName);

    List<Appointment> findByDoctorNameContainingIgnoreCase(String doctorName);

    List<Appointment> findByDoctorNameIgnoreCase(String doctorName);

    List<Appointment> findByStatus(String status);

    long countByStatus(String status);

    List<Appointment> findByDoctorNameIgnoreCaseAndStatus(
            String doctorName, String status);

    List<Appointment> findByDoctorNameIgnoreCaseAndStatusIn(
            String doctorName, List<String> statuses);

    List<Appointment> findByPatientNameIgnoreCase(String patientName);

    List<Appointment> findByPatientNameIgnoreCaseAndStatusIn(
            String patientName, List<String> statuses);
}
