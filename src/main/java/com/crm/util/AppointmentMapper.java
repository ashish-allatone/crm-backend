package com.crm.util;

import com.crm.dto.AppointmentListResponse;
import com.crm.dto.AppointmentResponse;
import com.crm.entity.Appointment;
import com.crm.entity.Patient;
import java.util.List;
import com.crm.dto.PatientTestResponse;

public class AppointmentMapper {

	public static AppointmentListResponse toListResponse(Appointment a) {

		Patient p = a.getPatient();

		return AppointmentListResponse.builder().appointmentId(a.getId())
				
				.patientId(a.getPatient().getId())
				.lmNo(String.format("HNC%03d", a.getPatient().getId()))

				.patientName(p.getPatientName()).mobile(p.getMobileNumber())

				.ageGender((p.getAge() != null ? p.getAge() : "") + " " + (p.getAgeType() != null ? p.getAgeType() : "")
						+ "/" + (p.getGender() != null ? p.getGender() : ""))

				.organizationName(a.getOrganization() != null ? a.getOrganization().getOrganizationName() : null)

//				.serviceProviderName(a.getServiceProvider() != null ? a.getServiceProvider().getName() : null)
				
				.diagnosticCenterName(
					    a.getDiagnosticCenter() != null
					        ? a.getDiagnosticCenter().getDcNameWithLocation()
					        : null
					)
				
				.visitType(a.getVisitType())

				.insuranceName(p.getInsurance() != null ? p.getInsurance().getInsuranceName() : null)

				.visitDate(a.getVisitDate() != null ? a.getVisitDate().toString() : null)
				
				.appointmentOutcome(
				        a.getAppointmentOutcome() != null
				                ? a.getAppointmentOutcome().name()
				                : null
				)

				.build();
	}
	
	 // 🔥 CREATE RESPONSE
//	public static AppointmentResponse toResponse(Appointment a) {
//
//	    return AppointmentResponse.builder()
//	            .id(a.getId())
//
//	            .patientName(a.getPatient().getPatientName())
//	            .organizationName(a.getOrganization().getOrganizationName())
//
//	            .serviceProviderName(
//	                    a.getServiceProvider() != null ? a.getServiceProvider().getName() : null
//	            )
//
//	            .visitDate(a.getVisitDate().toString())
//	            .visitTime(a.getVisitTime() != null ? a.getVisitTime().toString() : null)
//
//	            .status(a.getStatus())
//
//	            // 🔥 ADD THESE
//	            .patientId(a.getPatient().getId())
//	            .organizationId(a.getOrganization().getId())
//	            .serviceProviderId(
//	                    a.getServiceProvider() != null ? a.getServiceProvider().getId() : null
//	            )
//
//	            .build();
//	
	public static AppointmentResponse toResponse(Appointment a) {

	    return AppointmentResponse.builder()
	            .id(a.getId())
	            
	            

	            .patientName(a.getPatient().getPatientName())
	            .organizationName(a.getOrganization().getOrganizationName())

//	            .serviceProviderName(
//	                    a.getServiceProvider() != null ? a.getServiceProvider().getName() : null
//	            )

	            .visitDate(a.getVisitDate().toString())
	            .visitTime(a.getVisitTime() != null ? a.getVisitTime().toString() : null)

	            .status(a.getStatus())

	            // 🔥 EXISTING
	            .patientId(a.getPatient().getId())
	            .lmNo(String.format("HNC%03d", a.getPatient().getId()))
	            .organizationId(a.getOrganization().getId())
//	            .serviceProviderId(
//	                    a.getServiceProvider() != null ? a.getServiceProvider().getId() : null
//	            )
	            
	            .diagnosticCenterName(
	                    a.getDiagnosticCenter() != null
	                            ? a.getDiagnosticCenter().getName()
	                            : null
	            )

	            .diagnosticCenterId(
	                    a.getDiagnosticCenter() != null
	                            ? a.getDiagnosticCenter().getId()
	                            : null
	            )

	            // 🔥🔥 ADD THIS BLOCK (MAIN FIX)
	            .tests(
	                a.getPatient() != null && a.getPatient().getTests() != null
	                    ? a.getPatient().getTests().stream()
	                        .map(t -> PatientTestResponse.builder()
	                            .testId(t.getTest().getId())
	                            .testName(t.getTest().getTestName())
	                            .testType(t.getTestType())
	                            .sampleType(t.getSampleType())
	                            .build())
	                        .toList()
	                    : List.of()
	            )
	            
	            .appointmentOutcome(
	                    a.getAppointmentOutcome() != null
	                            ? a.getAppointmentOutcome().name()
	                            : null
	            )

	            .build();
	}
}