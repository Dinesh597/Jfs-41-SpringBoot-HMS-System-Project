
package com.hms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hms.entity.Patient;
import com.hms.entity.AppUser;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

	Optional<Patient> findByEmail(String email);

	List<Patient> findByPatientNameContainingIgnoreCase(String patientName);

	Page<Patient> findByPatientNameContainingIgnoreCase(String patientName, Pageable pageable);

	Optional<Patient> findByUser(AppUser user);
}
