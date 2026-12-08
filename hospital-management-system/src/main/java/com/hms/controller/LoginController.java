
package com.hms.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	@GetMapping("/default-dashboard")
	public String defaultDashboard(Authentication authentication) {

		if (authentication == null) {
			return "redirect:/login";
		}

		if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
			return "redirect:/admin/dashboard";
		}

		if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR"))) {
			return "redirect:/doctor/dashboard";
		}

		if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_RECEPTIONIST"))) {
			return "redirect:/receptionist/dashboard";
		}

		if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_PATIENT"))) {
			return "redirect:/patient/dashboard";
		}

		return "redirect:/login?error=true";
	}
}
