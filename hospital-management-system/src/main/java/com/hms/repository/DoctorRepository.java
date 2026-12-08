
package com.hms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hms.entity.Doctor;
import com.hms.entity.AppUser;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

	Optional<Doctor> findByEmail(String email);

	List<Doctor> findByDoctorNameContainingIgnoreCase(String doctorName);

	List<Doctor> findBySpecializationContainingIgnoreCase(String specialization);

	Optional<Doctor> findByUser(AppUser user);
}
