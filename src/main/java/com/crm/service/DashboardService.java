package com.crm.service;


import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.crm.dto.DashboardResponse;
import com.crm.entity.User;
import com.crm.repository.AppointmentRepository;
import com.crm.repository.PatientRepository;
import com.crm.repository.TestReportRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardService {
	
	private final PatientRepository patientRepo;
	private final AppointmentRepository appointmentRepo;
	private final TestReportRepository testReportRepo;
	private final AccessService accessService;
	
	public DashboardResponse getDashboard(Authentication authentication) {
		
		User user = accessService.getLoggedInUser(authentication);
		
		

		long totalPatients;
		long totalSamples;
		long totalReports;

//		if (accessService.isAdmin(user)) {
		if (accessService.canAccessAllOrganizations(user)) {

		    totalPatients = patientRepo.count();

		    totalSamples = appointmentRepo.count();

		    totalReports = testReportRepo.count();

		} else {

//		    Long organizationId = user.getOrganization().getId();
			Long organizationId = accessService.getOrganizationId(user);

		    totalPatients =
		            patientRepo.countByOrganizationId(organizationId);

		    totalSamples =
		            appointmentRepo.countByOrganizationId(organizationId);

		    totalReports =
		            testReportRepo.countByOrganizationId(organizationId);

		}

	    return DashboardResponse.builder()
	            .totalPatients(totalPatients)
	            .totalSamples(totalSamples)
	            .totalReports(totalReports)

	            // 🔥 dummy for now (later calculate karenge)
	            .avgTat("1D 2H 30M")
	            .todayTat("3H 20M")
	            .weekTat("2D 4H")
	            .monthTat("10D 5H")

	            .build();
	}
}
