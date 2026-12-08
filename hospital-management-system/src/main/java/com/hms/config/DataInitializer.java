
package com.hms.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.hms.entity.AppUser;
import com.hms.repository.UserRepository;

@Configuration
public class DataInitializer {

	@Bean
	public CommandLineRunner createDefaultUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {

		return args -> {

			createUser(userRepository, passwordEncoder, "Hospital Admin", "admin", "Admin@123", "ADMIN");

			createUser(userRepository, passwordEncoder, "Hospital Doctor", "doctor", "Doctor@123", "DOCTOR");

			createUser(userRepository, passwordEncoder, "Hospital Receptionist", "receptionist", "Reception@123",
					"RECEPTIONIST");

			createUser(userRepository, passwordEncoder, "Hospital Patient", "patient", "Patient@123", "PATIENT");

			System.out.println("HMS USERS INITIALIZED SUCCESSFULLY");
		};
	}

	private void createUser(UserRepository userRepository, PasswordEncoder passwordEncoder, String fullName,
			String username, String rawPassword, String role) {

		AppUser user = userRepository.findByUsername(username).orElseGet(AppUser::new);

		user.setFullName(fullName);
		user.setUsername(username);

		// Encode the password before saving
		user.setPassword(passwordEncoder.encode(rawPassword));

		user.setRole(role);

		userRepository.save(user);
	}
}
