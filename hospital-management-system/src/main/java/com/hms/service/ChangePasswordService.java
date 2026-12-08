
package com.hms.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hms.entity.AppUser;
import com.hms.repository.UserRepository;

@Service
public class ChangePasswordService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public ChangePasswordService(UserRepository userRepository, PasswordEncoder passwordEncoder) {

		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public String changePassword(String username, String currentPassword, String newPassword, String confirmPassword) {

		// Find logged-in user
		AppUser user = userRepository.findByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("User account not found."));

		// Allow only Doctor, Patient and Receptionist
		String role = user.getRole();

		if (!"DOCTOR".equals(role) && !"PATIENT".equals(role) && !"RECEPTIONIST".equals(role)) {

			return "Password change is not available for this account.";
		}

		// Verify current password
		if (!passwordEncoder.matches(currentPassword, user.getPassword())) {

			return "Current password is incorrect.";
		}

		// Validate new password
		if (newPassword == null || newPassword.length() < 8) {
			return "New password must contain at least 8 characters.";
		}

		// Confirm new password
		if (!newPassword.equals(confirmPassword)) {
			return "New passwords do not match.";
		}

		// Prevent reusing current password
		if (passwordEncoder.matches(newPassword, user.getPassword())) {

			return "New password must be different from current password.";
		}

		// Encrypt and save new password
		user.setPassword(passwordEncoder.encode(newPassword));

		userRepository.save(user);

		return "SUCCESS";
	}
}
