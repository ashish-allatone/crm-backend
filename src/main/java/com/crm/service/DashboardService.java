package com.crm.service;


import org.springframework.stereotype.Service;

import com.crm.dto.DashboardResponse;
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
	
	public DashboardResponse getDashboard() {
		
		

	    long totalPatients = patientRepo.count();
	    long totalSamples = appointmentRepo.count(); // ya sample table
	    long totalReports = testReportRepo.count();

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
