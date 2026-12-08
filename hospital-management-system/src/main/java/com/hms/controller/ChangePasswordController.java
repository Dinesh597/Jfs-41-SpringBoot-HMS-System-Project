
package com.hms.controller;

import java.security.Principal;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.service.ChangePasswordService;

@Controller
public class ChangePasswordController {

	private final ChangePasswordService changePasswordService;

	public ChangePasswordController(ChangePasswordService changePasswordService) {
		this.changePasswordService = changePasswordService;
	}

	// Check whether the logged-in user can change a password
	private boolean isAllowedUser(Authentication authentication) {

		return authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).anyMatch(
				role -> role.equals("ROLE_DOCTOR") || role.equals("ROLE_PATIENT") || role.equals("ROLE_RECEPTIONIST"));
	}

	// Display Change Password page
	@GetMapping("/change-password")
	public String showChangePassword(Authentication authentication) {

		if (!isAllowedUser(authentication)) {
			return "redirect:/admin/dashboard";
		}

		return "change-password";
	}

	// Process Change Password form
	@PostMapping("/change-password")
	public String changePassword(Principal principal, Authentication authentication,
			@RequestParam String currentPassword, @RequestParam String newPassword,
			@RequestParam String confirmPassword, RedirectAttributes redirectAttributes) {

		if (!isAllowedUser(authentication)) {
			return "redirect:/admin/dashboard";
		}

		String result = changePasswordService.changePassword(principal.getName(), currentPassword, newPassword,
				confirmPassword);

		if ("SUCCESS".equals(result)) {
			redirectAttributes.addFlashAttribute("successMessage", "Password changed successfully!");
		} else {
			redirectAttributes.addFlashAttribute("errorMessage", result);
		}

		return "redirect:/change-password";
	}
}
