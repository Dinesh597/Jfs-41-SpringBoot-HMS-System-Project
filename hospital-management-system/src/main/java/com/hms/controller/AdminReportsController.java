
package com.hms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.hms.service.AdminStatisticsService;

@Controller
@RequestMapping("/admin/reports")
public class AdminReportsController {

	private final AdminStatisticsService statisticsService;

	public AdminReportsController(AdminStatisticsService statisticsService) {
		this.statisticsService = statisticsService;
	}

	@GetMapping
	public String showReports(Model model) {

		model.addAttribute("totalDoctors", statisticsService.getTotalDoctors());

		model.addAttribute("totalPatients", statisticsService.getTotalPatients());

		model.addAttribute("totalReceptionists", statisticsService.getTotalReceptionists());

		model.addAttribute("totalAppointments", statisticsService.getTotalAppointments());

		model.addAttribute("pendingAppointments", statisticsService.getPendingAppointments());

		model.addAttribute("approvedAppointments", statisticsService.getApprovedAppointments());

		model.addAttribute("cancelledAppointments", statisticsService.getCancelledAppointments());

		return "admin-reports";
	}
}
