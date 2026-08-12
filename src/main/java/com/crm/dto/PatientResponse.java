package com.crm.dto;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PatientResponse {

	private Long id;

	private String title;
	private String patientName;
	private String gender;

	private String mobileCountryCode;
	private String mobileNumber;

	private String email;

	private String dob;
	private Integer age;
	private String ageType;

	private String address;

	private String country;
	private String state;
	private String city;

	private String nationalIdNumber;
	private String passportNumber;

	private String currency;
	private String proposalId;

	private Long organizationId;
	private String organizationName;

	private Long insuranceId;
	private String insuranceName;
	
	private String appointmentDate;
	private String serviceProviderName;
	private String diagnosticCenterName;
	
	private String registered;   // createdAt
	private String tat;

	private List<PatientTestResponse> tests;
	
	private Boolean hasAppointment;
	
	private String lmNo;
	private String status;
	
	private String cancellationReason;

	private String cancelledAt;

	private String cancelledBy;
}