package com.crm.service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.dto.RescheduleRequest;
import com.crm.dto.StatusRequest;
import com.crm.dto.StatusResponse;
import com.crm.dto.TpaCaseRegistrationRequest;
import com.crm.dto.TpaCaseRegistrationResponse;
import com.crm.entity.Appointment;
import com.crm.entity.DiagnosticCenter;
import com.crm.entity.Insurance;
import com.crm.entity.Organization;
import com.crm.entity.Patient;
import com.crm.entity.PatientTest;
import com.crm.entity.Test;
import com.crm.repository.AppointmentRepository;
import com.crm.repository.DiagnosticCenterRepository;
import com.crm.repository.InsuranceRepository;
import com.crm.repository.OrganizationRepository;
import com.crm.repository.PatientRepository;
import com.crm.repository.PatientTestRepository;
import com.crm.repository.TestRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
//@Transactional(rollbackFor = Exception.class)
public class TpaCaseService {
	
	private final DiagnosticCenterRepository diagnosticCenterRepo;
    private final PatientRepository patientRepo;
    private final AppointmentRepository appointmentRepo;
    
    private final TestRepository testRepo;

    private final PatientTestRepository patientTestRepo;
    
    private final OrganizationRepository organizationRepo;

    private final InsuranceRepository insuranceRepo;
    
    @Transactional(rollbackFor = Exception.class)
    public TpaCaseRegistrationResponse register(
            List<TpaCaseRegistrationRequest> requests
    ) {
    	
    	if (requests == null || requests.isEmpty()) {
    	    throw new RuntimeException(
    	        "At least one case registration request is required"
    	    );
    	}

    	TpaCaseRegistrationRequest req = requests.get(0);

    	if (req.getPackageSchedule() == null ||
    	        req.getPackageSchedule().isEmpty()) {
    	    throw new RuntimeException(
    	        "PackageSchedule is required"
    	    );
    	}

    	if (req.getMemberDetails() == null) {
    	    throw new RuntimeException(
    	        "MemberDetails is required"
    	    );
    	}

        // ✅ CREATE PATIENT
    	
    	
    	if (req.getClientUniqueId() == null ||
    	        req.getClientUniqueId().isBlank()) {

    	    throw new RuntimeException(
    	        "Client Unique ID is required"
    	    );
    	}
    	
//    	if (appointmentRepo.findByApplicationNumber(
//    	        req.getClientUniqueId()
//    	    ).isPresent()) {
//
//    	    throw new RuntimeException(
//    	        "Application already exists"
//    	    );
//    	}
    	
    	if (appointmentRepo.findByApplicationNumber(
    	        req.getClientUniqueId()
    	    ).isPresent()) {

    	    return TpaCaseRegistrationResponse.builder()
    	            .ResponseStatus("Failure")
    	            .ResponseMessage("Please enter a unique Client ID")
    	            .ProposalNo(req.getClientUniqueId())
    	            .TPA_Code(null)
    	            .build();
    	}

        Patient patient = new Patient();
        
//        Organization organization = organizationRepo
//                .findById(1L)
//                .orElseThrow(() ->
//                        new RuntimeException("Organization not found")
//                );

//        Insurance insurance = insuranceRepo
//                .findById(1L)
//                .orElseThrow(() ->
//                        new RuntimeException("Insurance not found")
//                );
        Insurance insurance = insuranceRepo
                .findById(
                        Long.valueOf(
                                req.getInsurerID()
                        )
                )
                .orElseThrow(() ->
                        new RuntimeException("Insurance not found")
                );
        if (insurance.getOrganization() == null) {
            throw new RuntimeException(
                    "Insurance is not mapped with any organization"
            );
        }
        Organization organization = insurance.getOrganization();

        if (organization == null) {
            throw new RuntimeException(
                    "No organization mapped with selected insurance"
            );
        }
        
        if ("Male".equalsIgnoreCase(
                req.getMemberDetails().getGender())) {

            patient.setTitle("Mr");
        }
        else if ("Female".equalsIgnoreCase(
                req.getMemberDetails().getGender())) {

            patient.setTitle("Mrs");
        }
        else {

            patient.setTitle("Mx");
        }

        patient.setPatientName(
                req.getMemberDetails().getName()
        );

        patient.setGender(
                req.getMemberDetails().getGender()
        );

        patient.setMobileNumber(
                req.getMemberDetails().getMobile()
        );

        patient.setEmail(
                req.getMemberDetails().getEmail()
        );

        patient.setAddress(
                req.getMemberDetails().getAddress()
        );

        patient.setCity(
                req.getMemberDetails().getCity()
        );

        patient.setState(
                req.getMemberDetails().getState()
        );

        patient.setCountry(
                req.getMemberDetails().getCountry()
        );
        
     // ✅ MOBILE COUNTRY CODE
        patient.setMobileCountryCode("+91");

        // ✅ DOB
        if (req.getMemberDetails().getDob() != null) {

            patient.setDob(
                    LocalDate.parse(
                            req.getMemberDetails()
                                    .getDob()
                                    .substring(0, 10)
                    )
            );

            // ✅ AGE CALCULATION
            int age = Period.between(
                    patient.getDob(),
                    LocalDate.now()
            ).getYears();

            patient.setAge(age);

            patient.setAgeType("YEAR");
        }

        // ✅ ORGANIZATION
        patient.setOrganization(organization);

        // ✅ INSURANCE
        patient.setInsurance(insurance);

        // ✅ CURRENCY
        patient.setCurrency("INR");

        patient.setProposalId(
                req.getClientUniqueId()
        );

        patient = patientRepo.save(patient);
        
        for (String testName : req.getTestCategory()) {

//        	 Test test = testRepo
//        	            .findByShortNameIgnoreCase(
//        	                    testName.trim()
//        	            )
//        	            .orElseThrow(() ->
//        	                    new RuntimeException(
//        	                            "Test not found: " + testName
//        	                    )
//        	            );
        	Test test = testRepo
        	        .findByShortNameIgnoreCaseAndOrganizationId(
        	                testName.trim(),
        	                organization.getId()
        	        )
        	        .orElseThrow(() ->
        	                new RuntimeException(
        	                        "Test not found : " + testName
        	                )
        	        );

            PatientTest patientTest = new PatientTest();

            patientTest.setPatient(patient);

            patientTest.setTest(test);

//            patientTest.setTestType("TPA");
            patientTest.setTestType(test.getTestType());

            patientTest.setSampleType(
                    test.getSampleType()
            );

            patientTestRepo.save(patientTest);
        }

        // ✅ CREATE APPOINTMENT

        Appointment appointment = new Appointment();

        appointment.setPatient(patient);

        appointment.setApplicationNumber(
                req.getClientUniqueId()
        );
        
        appointment.setOrganization(
                patient.getOrganization()
        );

        appointment.setVisitType(
                req.getPackageSchedule().get(0).getVisitType() == 1
                        ? "HOME_VISIT"
                        : "CENTER_VISIT"
        );

        appointment.setMedicalAddress(
                req.getPackageSchedule().get(0).getApptAddress()
        );
        
        appointment.setVisitDate(
        	    LocalDate.parse(
        	        req.getPackageSchedule()
        	            .get(0)
        	            .getProposedApptDate()
        	            .substring(0, 10)
        	    )
        	);

//        appointment.setDiagnosticCenterName(
//                req.getPackageSchedule().get(0).getLabName()
//        );
//        Long dcId = Long.parseLong(
//        	    req.getPackageSchedule().get(0).getLabId()
//        	);

//        	DiagnosticCenter dc = diagnosticCenterRepo.findById(dcId)
//        	        .orElseThrow(() -> new RuntimeException("DC not found"));
        
//        String dcCode =
//                req.getPackageSchedule()
//                        .get(0)
//                        .getLabId();
//
//        DiagnosticCenter dc =
//                diagnosticCenterRepo.findByDcCode(dcCode)
//                .orElseThrow(() ->
//                        new RuntimeException(
//                                "Diagnostic center not found"
//                        )
//                );
//        
//        String requestLabName =
//                req.getPackageSchedule()
//                        .get(0)
//                        .getLabName();
//
//        if (requestLabName != null &&
//            !requestLabName.trim().equalsIgnoreCase(dc.getName())) {
//
//            throw new RuntimeException(
//                "Lab name does not match selected LabId"
//            );
//        }
//        	
//        	Integer visitType =
//        		    req.getPackageSchedule().get(0).getVisitType();
//
//        		if (visitType == 1 &&
//        		    !Boolean.TRUE.equals(dc.getIsHomeVisitAvailable())) {
//
//        		    throw new RuntimeException(
//        		        "Selected diagnostic center does not support home visit"
//        		    );
//        		}
//
//        	appointment.setDiagnosticCenter(dc);
//
//        	appointment.setDiagnosticCenterName(dc.getName());
        
        Integer visitType =
                req.getPackageSchedule()
                        .get(0)
                        .getVisitType();
        if (visitType == null || (visitType != 0 && visitType != 1)) {
            throw new RuntimeException(
                "Invalid VisitType. Use 1 for Home Visit or 0 for Centre Visit"
            );
        }

        String dcCode =
                req.getPackageSchedule()
                        .get(0)
                        .getLabId();

        String requestLabName =
                req.getPackageSchedule()
                        .get(0)
                        .getLabName();

        DiagnosticCenter dc = null;

        /*
         * HOME VISIT
         * DC/Lab may not be available.
         */
        if (visitType == 1) {
        	
        	 String address =
        	            req.getPackageSchedule()
        	                    .get(0)
        	                    .getApptAddress();

        	    String city =
        	            req.getPackageSchedule()
        	                    .get(0)
        	                    .getApptCity();

        	    String pincode =
        	            req.getPackageSchedule()
        	                    .get(0)
        	                    .getApptPincode();

        	    if (address == null || address.isBlank()) {
        	        throw new RuntimeException(
        	                "ApptAddress is required for Home Visit"
        	        );
        	    }

        	    if (city == null || city.isBlank()) {
        	        throw new RuntimeException(
        	                "ApptCity is required for Home Visit"
        	        );
        	    }

        	    if (pincode == null || pincode.isBlank()) {
        	        throw new RuntimeException(
        	                "ApptPincode is required for Home Visit"
        	        );
        	    }

            // If DC is provided, validate it.
            if (dcCode != null && !dcCode.isBlank()) {

                dc = diagnosticCenterRepo.findByDcCode(dcCode)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Diagnostic center not found"
                                )
                        );

                // Validate LabName only when DC is provided
                if (requestLabName != null &&
                        !requestLabName.isBlank() &&
                        !requestLabName.trim()
                                .equalsIgnoreCase(dc.getName())) {

                    throw new RuntimeException(
                            "Lab name does not match selected LabId"
                    );
                }

                // If DC is provided for Home Visit,
                // verify that it supports Home Visit.
                if (!Boolean.TRUE.equals(
                        dc.getIsHomeVisitAvailable())) {

                    throw new RuntimeException(
                            "Selected diagnostic center does not support home visit"
                    );
                }
            }

            // If dcCode is null/blank:
            // allow Home Visit without Diagnostic Center.

        } else {

            /*
             * CENTRE VISIT
             * DC/Lab is mandatory.
             */

            if (dcCode == null || dcCode.isBlank()) {

                throw new RuntimeException(
                        "LabId is required for Centre Visit"
                );
            }

            dc = diagnosticCenterRepo.findByDcCode(dcCode)
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Diagnostic center not found"
                            )
                    );

            if (requestLabName == null ||
                    requestLabName.isBlank()) {

                throw new RuntimeException(
                        "LabName is required for Centre Visit"
                );
            }

            if (!requestLabName.trim()
                    .equalsIgnoreCase(dc.getName())) {

                throw new RuntimeException(
                        "Lab name does not match selected LabId"
                );
            }
            
            if (!Boolean.TRUE.equals(dc.getIsCentreVisitAvailable())) {
                throw new RuntimeException(
                    "Selected diagnostic center does not support centre visit"
                );
            }
        }

        /*
         * Appointment DC information
         *
         * For Home Visit without DC:
         * dc will be null.
         */
        appointment.setDiagnosticCenter(dc);

        appointment.setDiagnosticCenterName(
                dc != null ? dc.getName() : null
        );
        
        appointment.setMahsRequestId(
        	    "MHS-" + System.currentTimeMillis()
        	);

        appointment.setTpaStatus("BOOKED");
        appointment.setHiStatus("PENDING");

        appointment.setTpaCode(
                "TPA-" + System.currentTimeMillis()
        );
        
        appointment.setVisitSlot(
        	    req.getPackageSchedule()
        	        .get(0)
        	        .getProposedApptTime()
        	);

        appointmentRepo.save(appointment);

        return TpaCaseRegistrationResponse.builder()
                .ResponseStatus("Success")
                .ResponseMessage("Data saved successfully")
                .ProposalNo(req.getClientUniqueId())
                .TPA_Code(appointment.getTpaCode())
                .build();
    }
    
    public StatusResponse getStatus(StatusRequest req) {

        Appointment a = appointmentRepo
                .findByApplicationNumber(req.getApplicationNumber())
                .orElseThrow(() -> new RuntimeException("Case not found"));

        return StatusResponse.builder()
                .Status(a.getTpaStatus())
                .MahsRequestId(a.getMahsRequestId())
                .VisitType(a.getVisitType())
                .VisitDate(
                        a.getVisitDate() != null
                                ? a.getVisitDate().toString()
                                : null
                )
                .MedicalCompleteDate(
                        a.getMedicalCompleteDate() != null
                                ? a.getMedicalCompleteDate().toString()
                                : null
                )
                .ReportUploadDate(
                        a.getReportUploadDate() != null
                                ? a.getReportUploadDate().toString()
                                : null
                )
                .VisitSlot(a.getVisitSlot())
                .HIStatus(a.getHiStatus())
                .IsRescheduled(a.getIsRescheduled())
                .MedicalAddress(a.getMedicalAddress())
//                .DiagnosticCenterName(a.getDiagnosticCenterName())
                .DiagnosticCenterName(
                	    a.getDiagnosticCenter() != null
                	        ? a.getDiagnosticCenter().getName()
                	        : null
                	)
                .build();
    }
    
//    public TpaCaseRegistrationResponse reschedule(
//            RescheduleRequest req
//    ) {
//    	
//    	if (req.getApplicationNumber() == null ||
//    	        req.getApplicationNumber().isBlank()) {
//
//    	    throw new RuntimeException(
//    	        "Application Number is required"
//    	    );
//    	}
//
//    	if (req.getTpaCode() == null ||
//    	        req.getTpaCode().isBlank()) {
//
//    	    throw new RuntimeException(
//    	        "TPA Code is required"
//    	    );
//    	}
//
//    	Appointment a = appointmentRepo
//    	        .findByApplicationNumberAndTpaCode(
//    	                req.getApplicationNumber(),
//    	                req.getTpaCode()
//    	        )
//    	        .orElseThrow(() ->
//    	            new RuntimeException(
//    	                "Case not found for Application Number: "
//    	                + req.getApplicationNumber()
//    	                + " and TPA Code: "
//    	                + req.getTpaCode()
//    	            )
//    	        );
//        
//        
//        
//        if (req.getVisitDate() == null ||
//        	    req.getVisitDate().isBlank()) {
//        	
//        	    throw new RuntimeException(
//        	        "Visit date is required"
//        	    );
//        	}
//
//        a.setVisitDate(
//                LocalDate.parse(req.getVisitDate())
//        );
//        
//     // ✅ RESET MEDICAL FLOW
//        a.setReportUploadDate(null);
//
//        a.setMedicalCompleteDate(null);
//
//        a.setHiStatus("PENDING");
//
//        a.setIsRescheduled(true);
//
//        a.setTpaStatus("RESCHEDULED");
//        a.setVisitSlot(req.getVisitSlot());
//
//        appointmentRepo.save(a);
//
//        return TpaCaseRegistrationResponse.builder()
//                .ResponseStatus("Success")
//                .ResponseMessage("Case Rescheduled Successfully")
//                .ProposalNo(req.getApplicationNumber())
//                .TPA_Code(a.getTpaCode())
//                .build();
//    }
    
    public TpaCaseRegistrationResponse reschedule(
            RescheduleRequest req) {

        if (req.getTpaCode() == null ||
                req.getTpaCode().isBlank()) {
            throw new RuntimeException("TPA Code is required");
        }

        if (req.getVisitDate() == null ||
                req.getVisitDate().isBlank()) {
            throw new RuntimeException("Visit date is required");
        }

        Appointment a = appointmentRepo
                .findByTpaCode(req.getTpaCode())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Case not found for TPA Code: "
                                        + req.getTpaCode()
                        )
                );

        a.setVisitDate(LocalDate.parse(req.getVisitDate()));
        a.setVisitSlot(req.getVisitSlot());

        // Reset medical flow
        a.setReportUploadDate(null);
        a.setMedicalCompleteDate(null);
        a.setHiStatus("PENDING");

        a.setIsRescheduled(true);
        a.setTpaStatus("RESCHEDULED");

        appointmentRepo.save(a);

        return TpaCaseRegistrationResponse.builder()
                .ResponseStatus("Success")
                .ResponseMessage("Case Rescheduled Successfully")
                .ProposalNo(a.getApplicationNumber())
                .TPA_Code(a.getTpaCode())
                .build();
    }
}
