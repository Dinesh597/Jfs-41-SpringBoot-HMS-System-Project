
package com.hms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hms.entity.Receptionist;
import com.hms.entity.AppUser;

@Repository
public interface ReceptionistRepository extends JpaRepository<Receptionist, Long> {

	Optional<Receptionist> findByEmail(String email);

	List<Receptionist> findByReceptionistNameContainingIgnoreCase(String receptionistName);

	Optional<Receptionist> findByUser(AppUser user);

	boolean existsByUserIsNotNull();
}
