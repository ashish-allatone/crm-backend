package com.crm.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.dpdp.service.DpdpIntegrationService;
import com.crm.dto.CancelRegistrationRequest;
import com.crm.dto.DpdpConsentRequest;
import com.crm.dto.DpdpPrivacyNoticeResponse;
import com.crm.dto.PatientRequest;
import com.crm.dto.PatientResponse;
import com.crm.dto.PatientTestRequest;
import com.crm.dto.PatientTestResponse;
import com.crm.entity.Appointment;
import com.crm.entity.Insurance;
import com.crm.entity.Organization;
import com.crm.entity.Patient;
import com.crm.entity.PatientTest;
import com.crm.entity.Test;
import com.crm.entity.User;
import com.crm.enums.PatientStatus;
import com.crm.exception.ResourceNotFoundException;
import com.crm.repository.AppointmentRepository;
import com.crm.repository.InsuranceRepository;
import com.crm.repository.OrganizationRepository;
import com.crm.repository.PatientRepository;
import com.crm.repository.TestRepository;
import com.crm.repository.UserRepository;
import com.crm.util.PatientMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

	private final PatientRepository patientRepo;
	private final TestRepository testRepo;
	private final OrganizationRepository orgRepo;
	private final InsuranceRepository insRepo;
	private final UserRepository userRepository;
	private final AccessService accessService;
	private final AppointmentRepository appointmentRepository;
	private final DpdpIntegrationService dpdpIntegrationService;
    
	@Transactional
	@Override
	public PatientResponse create(PatientRequest request , Authentication authentication) {
		
		String username = authentication.getName();

		User user = userRepository.findByUsername(username)
		        .orElseThrow(() -> new RuntimeException("User not found"));
		
		
		if (request.getProposalId() == null
		        || request.getProposalId().isBlank()) {

		    throw new RuntimeException("Proposal number is required.");
		}

		String proposalId = request.getProposalId().trim();

		if (patientRepo.existsByProposalId(proposalId)) {

		    throw new RuntimeException(
		        "Patient registration already exists for proposal number: "
		        + proposalId
		    );
		}

		boolean isAdmin = user.getRoles()
		        .stream()
		        .anyMatch(role ->
		                role.getName().equalsIgnoreCase("Admin")
		        );

		Organization org;
		
		if (request.getTests() == null
		        || request.getTests().isEmpty()) {

		    throw new RuntimeException(
		            "At least one test is required."
		    );

		}

		if (isAdmin) {

		    org = getOrganization(
		            request.getOrganizationId()
		    );

		} else {

		    org = user.getOrganization();
		}

//		Organization org = getOrganization(request.getOrganizationId());
		Insurance ins = getInsurance(request.getInsuranceId());

		Patient patient = PatientMapper.toEntity(request, org, ins);
		
		patient.setStatus(PatientStatus.ACTIVE);

//		List<PatientTest> testList = mapTests(request.getTests(), patient);
		List<PatientTest> testList = mapTests(
		        request.getTests(),
		        patient,
		        user,
		        isAdmin
		);

		patient.setTests(testList);

		Patient saved = patientRepo.save(patient);
		
		DpdpPrivacyNoticeResponse notice =
		        dpdpIntegrationService.getLatestPrivacyNotice();

		DpdpConsentRequest consent =
		        new DpdpConsentRequest();

		consent.setSourceApplication("CRM");

		consent.setEntityType("PATIENT");

		consent.setEntityId(saved.getId());

		consent.setEntityName(saved.getPatientName());

		consent.setEmail(saved.getEmail());

		consent.setMobile(saved.getMobileNumber());

//		consent.setPurposeId(1L);
		consent.setPurposeCode(
		        "PATIENT_REGISTRATION");

		consent.setPrivacyNoticeVersion(
		        notice.getVersion());
		
		consent.setPrivacyNoticeId(
		        notice.getId());

		consent.setPrivacyNoticeTitle(
		        notice.getTitle());

		consent.setPrivacyNoticePublishedAt(
		        notice.getPublishedAt());

		consent.setConsentMethod(
		        "SYSTEM_API");

		consent.setConsentSource(
		        "CRM");

		consent.setAcceptedBy(
		        authentication.getName());

		consent.setConsentGiven(true);

		consent.setRemarks(
		        "Consent captured during patient registration.");

		dpdpIntegrationService.saveConsent(consent);

		return mapResponse(saved);
	}

	@Override
	public PatientResponse update(Long id, PatientRequest request , Authentication authentication) {

	    Patient existing = patientRepo.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
	    
	    String username = authentication.getName();

	    User user = userRepository.findByUsername(username)
	            .orElseThrow(() -> new RuntimeException("User not found"));

	    boolean isAdmin = user.getRoles()
	            .stream()
	            .anyMatch(role ->
	                    role.getName().equalsIgnoreCase("Admin")
	            );
	    
	    if (request.getTests() == null
	            || request.getTests().isEmpty()) {

	        throw new RuntimeException(
	                "At least one test is required."
	        );

	    }

	    Organization org;

	    if (isAdmin) {

	        org = getOrganization(
	                request.getOrganizationId()
	        );

	    } else {

	        org = user.getOrganization();
	    }

//	    Organization org = getOrganization(request.getOrganizationId());
	    Insurance ins = getInsurance(request.getInsuranceId());

	    // ✅ ALL FIELDS UPDATE
	    existing.setTitle(request.getTitle());
	    existing.setPatientName(request.getPatientName());
	    existing.setGender(request.getGender());

	    existing.setMobileCountryCode(request.getMobileCountryCode());
	    existing.setMobileNumber(request.getMobileNumber());

	    existing.setEmail(request.getEmail());

	    // ✅ DOB FIX
	    if (request.getDob() != null && !request.getDob().isEmpty()) {
	        existing.setDob(LocalDate.parse(request.getDob()));
	    }

	    // ✅ AGE FIX
	    existing.setAge(request.getAge());
	    existing.setAgeType(request.getAgeType());

	    existing.setAddress(request.getAddress());

	    existing.setCountry(request.getCountry());
	    existing.setState(request.getState());
	    existing.setCity(request.getCity());

	    existing.setNationalIdNumber(request.getNationalIdNumber());
	    existing.setPassportNumber(request.getPassportNumber());

	    // ✅ CURRENCY FIX (IMPORTANT)
	    existing.setCurrency(request.getCurrency());
	    
	    String proposalId = request.getProposalId() != null
	            ? request.getProposalId().trim()
	            : null;

	    if (proposalId == null || proposalId.isBlank()) {

	        throw new RuntimeException(
	                "Proposal number is required."
	        );
	    }

	    Optional<Patient> patientWithProposal =
	            patientRepo.findByProposalId(proposalId);

	    if (patientWithProposal.isPresent()
	            && !patientWithProposal.get().getId().equals(id)) {

	        throw new RuntimeException(
	                "Proposal number already belongs to another patient: "
	                        + proposalId
	        );
	    }

	    existing.setProposalId(proposalId);

	    

	    existing.setOrganization(org);
	    existing.setInsurance(ins);

	    // 🔥 Replace tests
	    existing.getTests().clear();
//	    existing.getTests().addAll(mapTests(request.getTests(), existing));
	    existing.getTests().addAll(
	            mapTests(
	                    request.getTests(),
	                    existing,
	                    user,
	                    isAdmin
	            )
	    );

	    Patient updated = patientRepo.save(existing);

	    return mapResponse(updated);
	}

	@Override
	public PatientResponse getById(Long id) {
		Patient patient = patientRepo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

		return mapResponse(patient);
	}

//	@Override
//	public List<PatientResponse> getAll() {
//		return patientRepo.findAll().stream().map(this::mapResponse).toList();
//	}
	@Override
	public List<PatientResponse> getAll(Authentication authentication) {

	    String username = authentication.getName();

	    User user = userRepository.findByUsername(username)
	            .orElseThrow(() ->
	                    new RuntimeException("User not found"));

	    boolean isAdmin = user.getRoles()
	            .stream()
	            .anyMatch(role ->
	                    role.getName().equalsIgnoreCase("Admin")
	            );

	    List<Patient> patients;

	    // ADMIN OR ALL ORGANIZATION ACCESS
	    if (isAdmin || Boolean.TRUE.equals(user.getAllOrganizations())) {

	        patients = patientRepo.findAll();

	    } else {

	        if (user.getOrganization() == null) {
	            throw new RuntimeException(
	                    "Organization not assigned to user"
	            );
	        }

	        Long organizationId =
	                user.getOrganization().getId();

	        patients = patientRepo.findByOrganizationId(
	                organizationId
	        );
	    }

	    return patients.stream()
	            .map(this::mapResponse)
	            .toList();
	}

	@Override
	public void cancelRegistration(

	        Long id,

	        CancelRegistrationRequest request,

	        Authentication authentication

	) {

	    Patient patient = patientRepo.findById(id)
	            .orElseThrow(() ->
	                    new ResourceNotFoundException("Patient not found"));

	    User user = accessService.getLoggedInUser(authentication);

	    if (!accessService.isAdmin(user)) {
	        throw new RuntimeException("Only Admin can cancel patient");
	    }

//	    if (appointmentRepository.existsByPatientId(id)) {
//	        throw new RuntimeException(
//	                "Patient cannot be deleted because appointments exist."
//	        );
//	    }

//	    patientRepo.delete(patient);
//	    patient.setStatus(PatientStatus.REGISTRATION_CANCELLED);
//	    patientRepo.save(patient);
	    
	    patient.setStatus(PatientStatus.REGISTRATION_CANCELLED);

	    patient.setCancellationReason(
	            request.getReason()
	    );

	    patient.setCancelledAt(
	            LocalDateTime.now()
	    );

	    patient.setCancelledBy(
	            user.getUsername()
	    );

	    patientRepo.save(patient);
	}

	// ================= HELPER METHODS =================

	private Organization getOrganization(Long id) {
		if (id == null)
			return null;
		return orgRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
	}

	private Insurance getInsurance(Long id) {
		if (id == null)
			return null;
		return insRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Insurance not found"));
	}

//	private List<PatientTest> mapTests(List<PatientTestRequest> tests, Patient patient ,User user,
//	        boolean isAdmin) {
//		
//		Test test = testRepo.findById(t.getTestId())
//		        .orElseThrow(() -> new ResourceNotFoundException("Test not found"));
//
//		if (!isAdmin) {
//
//		    if (user.getOrganization() == null) {
//		        throw new RuntimeException(
//		                "Organization not assigned to user"
//		        );
//		    }
//
//		    if (test.getOrganization() == null
//		            || !test.getOrganization().getId()
//		                    .equals(user.getOrganization().getId())) {
//
//		        throw new RuntimeException(
//		                "You are not allowed to assign this test"
//		        );
//		    }
//		}
//
//		PatientTest pt = new PatientTest();
//		pt.setTest(test);
//
//		if (tests == null)
//			return List.of();
//
//		return tests.stream().map(t -> {
//
//			Test test = testRepo.findById(t.getTestId())
//					.orElseThrow(() -> new ResourceNotFoundException("Test not found"));
//
//			PatientTest pt = new PatientTest();
//			pt.setTest(test);
//			pt.setTestType(t.getTestType());
//			pt.setSampleType(t.getSampleType());
//			pt.setPatient(patient);
//
//			return pt;
//
//		}).toList();
//	}
	private List<PatientTest> mapTests(
	        List<PatientTestRequest> tests,
	        Patient patient,
	        User user,
	        boolean isAdmin
	) {

	    if (tests == null)
	        return List.of();

	    return tests.stream().map(t -> {
	    	
	    	if (t.getTestId() == null) {

	    	    throw new RuntimeException(
	    	            "Please select a test."
	    	    );

	    	}

	        Test test = testRepo.findById(t.getTestId())
	                .orElseThrow(() ->
	                        new ResourceNotFoundException("Test not found"));

	        // ✅ Non-admin can assign only own organization tests
	        if (!isAdmin) {

	            if (user.getOrganization() == null) {
	                throw new RuntimeException(
	                        "Organization not assigned to user"
	                );
	            }

	            if (test.getOrganization() == null
	                    || !test.getOrganization().getId()
	                            .equals(user.getOrganization().getId())) {

	                throw new RuntimeException(
	                        "You are not allowed to assign this test"
	                );
	            }
	        }

	        PatientTest pt = new PatientTest();
	        pt.setTest(test);
	        pt.setTestType(t.getTestType());
	        pt.setSampleType(t.getSampleType());
	        pt.setPatient(patient);

	        return pt;

	    }).toList();
	}

//	private PatientResponse mapResponse(Patient p) {
//		
//		String registered = p.getCreatedAt() != null 
//		        ? p.getCreatedAt().toString() 
//		        : null;
//
//		String tat = null;
//
//		if (p.getCreatedAt() != null && latest != null && latest.getVisitDate() != null) {
//
//		    LocalDateTime reg = p.getCreatedAt();
//		    LocalDateTime app = latest.getVisitDate().atStartOfDay(); // date → datetime
//
//		    Duration duration = Duration.between(reg, app);
//
//		    long hours = duration.toHours();
//		    long days = hours / 24;
//		    long remainingHours = hours % 24;
//
//		    if (hours < 24) {
//		        tat = hours + " hrs";
//		    } else {
//		        tat = days + " days " + remainingHours + " hrs";
//		    }
//		}
//		
//		Appointment latest = (p.getAppointments() != null && !p.getAppointments().isEmpty())
//		        ? p.getAppointments().stream().reduce((first, second) -> second).orElse(null)
//		        : null;
//
//		String appointmentDate = latest != null ? latest.getVisitDate().toString() : null;
//
//	    String serviceProviderName = latest != null && latest.getServiceProvider() != null
//	            ? latest.getServiceProvider().getName()
//	            : null;
//
//		return PatientResponse.builder().id(p.getId())
//
//				.title(p.getTitle()).patientName(p.getPatientName()).gender(p.getGender())
//
//				.mobileCountryCode(p.getMobileCountryCode()).mobileNumber(p.getMobileNumber())
//
//				.email(p.getEmail())
//
//				.dob(p.getDob() != null ? p.getDob().toString() : null).age(p.getAge()).ageType(p.getAgeType())
//
//				.address(p.getAddress())
//
//				.country(p.getCountry()).state(p.getState()).city(p.getCity())
//
//				.nationalIdNumber(p.getNationalIdNumber()).passportNumber(p.getPassportNumber())
//
//				.currency(p.getCurrency()).proposalId(p.getProposalId())
//
//				.organizationId(p.getOrganization() != null ? p.getOrganization().getId() : null)
//				.organizationName(p.getOrganization() != null ? p.getOrganization().getOrganizationName() : null)
//
//				.insuranceId(p.getInsurance() != null ? p.getInsurance().getId() : null)
//				.insuranceName(p.getInsurance() != null ? p.getInsurance().getInsuranceName() : null)
//
//				.tests(p.getTests().stream()
//						.map(t -> PatientTestResponse.builder().testId(t.getTest().getId())
//								.testName(t.getTest().getTestName()).testType(t.getTestType())
//								.sampleType(t.getSampleType()).build())
//						.toList())
//				.appointmentDate(appointmentDate)
//				.serviceProviderName(serviceProviderName)
//				.registered(registered)
//				.tat(tat)
//
//				.build();
//	}
	private PatientResponse mapResponse(Patient p) {

	    // ✅ FIRST DEFINE latest
	    Appointment latest = (p.getAppointments() != null && !p.getAppointments().isEmpty())
	            ? p.getAppointments().stream().reduce((first, second) -> second).orElse(null)
	            : null;
	    
	    String lmNo = String.format("HNC%03d", p.getId());
	    
	    boolean hasAppointment =
	            p.getAppointments() != null &&
	            !p.getAppointments().isEmpty();

	    // ✅ REGISTERED
	    String registered = p.getCreatedAt() != null 
	            ? p.getCreatedAt().toString() 
	            : null;

	    // ✅ TAT
	    String tat = null;

	    if (p.getCreatedAt() != null && latest != null && latest.getVisitDate() != null) {

	        LocalDateTime reg = p.getCreatedAt();
	        LocalDateTime app = latest.getVisitDate().atStartOfDay();

	        Duration duration = Duration.between(reg, app);

	        long hours = duration.toHours();
	        long days = hours / 24;
	        long remainingHours = hours % 24;

	        if (hours < 24) {
	            tat = hours + " hrs";
	        } else {
	            tat = days + " days " + remainingHours + " hrs";
	        }
	    }

	    // ✅ OTHER FIELDS
	    String appointmentDate = latest != null ? latest.getVisitDate().toString() : null;

//	    String serviceProviderName = (latest != null && latest.getServiceProvider() != null)
//	            ? latest.getServiceProvider().getName()
//	            : null;
	    String diagnosticCenterName =
	            (latest != null && latest.getDiagnosticCenter() != null)
	                    ? latest.getDiagnosticCenter().getDcNameWithLocation()
	                    : null;

	    return PatientResponse.builder()
	            .id(p.getId())
	            .title(p.getTitle())
	            .lmNo(lmNo)
	            .patientName(p.getPatientName())
	            .gender(p.getGender())

	            .mobileCountryCode(p.getMobileCountryCode())
	            .mobileNumber(p.getMobileNumber())

	            .email(p.getEmail())

	            .dob(p.getDob() != null ? p.getDob().toString() : null)
	            .age(p.getAge())
	            .ageType(p.getAgeType())

	            .address(p.getAddress())

	            .country(p.getCountry())
	            .state(p.getState())
	            .city(p.getCity())

	            .nationalIdNumber(p.getNationalIdNumber())
	            .passportNumber(p.getPassportNumber())

	            .currency(p.getCurrency())
	            .proposalId(p.getProposalId())

	            .organizationId(p.getOrganization() != null ? p.getOrganization().getId() : null)
	            .organizationName(p.getOrganization() != null ? p.getOrganization().getOrganizationName() : null)

	            .insuranceId(p.getInsurance() != null ? p.getInsurance().getId() : null)
	            .insuranceName(p.getInsurance() != null ? p.getInsurance().getInsuranceName() : null)

	            .tests(p.getTests().stream()
	                    .map(t -> PatientTestResponse.builder()
	                            .testId(t.getTest().getId())
	                            .testName(t.getTest().getTestName())
	                            .testType(t.getTestType())
	                            .sampleType(t.getSampleType())
	                            .build())
	                    .toList())

	            .appointmentDate(appointmentDate)
//	            .serviceProviderName(serviceProviderName)
	            .diagnosticCenterName(diagnosticCenterName)
	            .registered(registered)
	            .tat(tat)
	            .status(
	                    p.getStatus() != null
	                            ? p.getStatus().name()
	                            : PatientStatus.ACTIVE.name()
	            )

	            .cancellationReason(
	                    p.getCancellationReason()
	            )

	            .cancelledAt(
	                    p.getCancelledAt() != null
	                            ? p.getCancelledAt().toString()
	                            : null
	            )

	            .cancelledBy(
	                    p.getCancelledBy()
	            )
	            .hasAppointment(hasAppointment)

	            .build();
	}
	
//	@Override
//    public Page<PatientResponse> getPatients(int page, int size, String search) {
//
//        Pageable pageable = PageRequest.of(page, size);
//
//        Page<Patient> patientPage;
//
//        if (search == null || search.isEmpty()) {
//        	patientPage = patientRepo.findAll(pageable);
//        } else {
//        	patientPage = patientRepo.searchPatients(search, pageable);
//        }
//
//        return patientPage.map(this::mapResponse);
//    }
	@Override
	public Page<PatientResponse> getPatients(
	        int page,
	        int size,
	        String search,
	        Authentication authentication
	) {

	    Pageable pageable = PageRequest.of(page, size);

	    String username = authentication.getName();

	    User user = userRepository.findByUsername(username)
	            .orElseThrow(() -> new RuntimeException("User not found"));

	    boolean isAdmin = user.getRoles()
	            .stream()
	            .anyMatch(role ->
	                    role.getName().equalsIgnoreCase("Admin")
	            );

	    Page<Patient> patientPage;

	    // ADMIN => ALL PATIENTS
//	    if (isAdmin) {
//
//	        if (search == null || search.isEmpty()) {
//
//	            patientPage = patientRepo.findAll(pageable);
//
//	        } else {
//
//	            patientPage = patientRepo.searchPatients(
//	                    search,
//	                    pageable
//	            );
//	        }
//
//	    } else {
//
//	        if (user.getOrganization() == null) {
//	            throw new RuntimeException(
//	                    "Organization not assigned to user"
//	            );
//	        }
//
//	        Long organizationId =
//	                user.getOrganization().getId();
//
//	        if (search == null || search.isEmpty()) {
//
//	            patientPage =
//	                    patientRepo.findByOrganizationId(
//	                            organizationId,
//	                            pageable
//	                    );
//
//	        } else {
//
//	            patientPage =
//	                    patientRepo.searchPatientsByOrganization(
//	                            organizationId,
//	                            search,
//	                            pageable
//	                    );
//	        }
//	    }
	    if (isAdmin || Boolean.TRUE.equals(user.getAllOrganizations())) {

	        // ADMIN OR NON-ADMIN WITH ALL ORGANIZATION ACCESS

	        if (search == null || search.isEmpty()) {

	            patientPage = patientRepo.findAll(pageable);

	        } else {

	            patientPage = patientRepo.searchPatients(
	                    search,
	                    pageable
	            );
	        }

	    } else {

	        // NON-ADMIN → ONLY OWN ORGANIZATION

	        if (user.getOrganization() == null) {
	            throw new RuntimeException(
	                    "Organization not assigned to user"
	            );
	        }

	        Long organizationId =
	                user.getOrganization().getId();

	        if (search == null || search.isEmpty()) {

	            patientPage =
	                    patientRepo.findByOrganizationId(
	                            organizationId,
	                            pageable
	                    );

	        } else {

	            patientPage =
	                    patientRepo.searchPatientsByOrganization(
	                            organizationId,
	                            search,
	                            pageable
	                    );
	        }
	    }

	    return patientPage.map(this::mapResponse);
	}
}