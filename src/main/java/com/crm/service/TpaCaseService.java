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

    public TpaCaseRegistrationResponse register(
            List<TpaCaseRegistrationRequest> requests
    ) {

        // ✅ CREATE PATIENT
    	
    	TpaCaseRegistrationRequest req = requests.get(0);
    	
    	if (appointmentRepo.findByApplicationNumber(
    	        req.getClientUniqueId()
    	    ).isPresent()) {

    	    throw new RuntimeException(
    	        "Application already exists"
    	    );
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
        
        String dcCode =
                req.getPackageSchedule()
                        .get(0)
                        .getLabId();

        DiagnosticCenter dc =
                diagnosticCenterRepo.findByDcCode(dcCode)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Diagnostic center not found"
                        )
                );
        
        String requestLabName =
                req.getPackageSchedule()
                        .get(0)
                        .getLabName();

        if (requestLabName != null &&
            !requestLabName.trim().equalsIgnoreCase(dc.getName())) {

            throw new RuntimeException(
                "Lab name does not match selected LabId"
            );
        }
        	
        	Integer visitType =
        		    req.getPackageSchedule().get(0).getVisitType();

        		if (visitType == 1 &&
        		    !Boolean.TRUE.equals(dc.getIsHomeVisitAvailable())) {

        		    throw new RuntimeException(
        		        "Selected diagnostic center does not support home visit"
        		    );
        		}

        	appointment.setDiagnosticCenter(dc);

        	appointment.setDiagnosticCenterName(dc.getName());
        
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
    
    public TpaCaseRegistrationResponse reschedule(
            String applicationNumber,
            RescheduleRequest req
    ) {

        Appointment a = appointmentRepo
                .findByApplicationNumber(applicationNumber)
                .orElseThrow(() -> new RuntimeException("Case not found"));
        
        if (req.getVisitDate() == null ||
        	    req.getVisitDate().isBlank()) {
        	
        	    throw new RuntimeException(
        	        "Visit date is required"
        	    );
        	}

        a.setVisitDate(
                LocalDate.parse(req.getVisitDate())
        );
        
     // ✅ RESET MEDICAL FLOW
        a.setReportUploadDate(null);

        a.setMedicalCompleteDate(null);

        a.setHiStatus("PENDING");

        a.setIsRescheduled(true);

        a.setTpaStatus("RESCHEDULED");
        a.setVisitSlot(req.getVisitSlot());

        appointmentRepo.save(a);

        return TpaCaseRegistrationResponse.builder()
                .ResponseStatus("Success")
                .ResponseMessage("Case Rescheduled Successfully")
                .ProposalNo(applicationNumber)
                .TPA_Code(a.getTpaCode())
                .build();
    }
}
