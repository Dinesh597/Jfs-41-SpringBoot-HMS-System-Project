
package com.hms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

	@GetMapping("/admin/dashboard")
	public String adminDashboard() {
		return "admin-dashboard";
	}

	@GetMapping("/doctor/dashboard")
	public String doctorDashboard() {
		return "doctor-dashboard";
	}

	@GetMapping("/receptionist/dashboard")
	public String receptionistDashboard() {
		return "receptionist-dashboard";
	}

	@GetMapping("/patient/dashboard")
	public String patientDashboard() {
		return "patient-dashboard";
	}
}
