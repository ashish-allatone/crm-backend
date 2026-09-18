package com.crm.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.crm.dto.PatientReportResponse;
import com.crm.entity.Appointment;
import com.crm.entity.Patient;
import com.crm.entity.TestReport;
import com.crm.entity.User;
import com.crm.enums.PatientReportStatus;
import com.crm.repository.PatientRepository;
import com.crm.repository.TestReportRepository;
import com.crm.repository.TestResultRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PatientReportServiceImpl implements PatientReportService {

    private final PatientRepository patientRepository;

    private final TestResultRepository testResultRepository;

    private final TestReportRepository testReportRepository;

    private final AccessService accessService;

    @Override
    public Page<PatientReportResponse> getPatientsReport(

            int page,

            int size,

            String search,

            PatientReportStatus status,

            LocalDate fromDate,

            LocalDate toDate,

            Authentication authentication) {

        User user = accessService.getLoggedInUser(authentication);

        Pageable pageable = PageRequest.of(page, size);

        Page<Patient> patientPage;

        // ==========================
        // ADMIN
        // ==========================

        if (accessService.isAdmin(user)) {

            if (search == null || search.isBlank()) {

                patientPage = patientRepository.findAll(pageable);

            } else {

                patientPage = patientRepository.searchPatients(
                        search,
                        pageable
                );
            }

        }

        // ==========================
        // NORMAL USER
        // ==========================

        else {
        	
        	accessService.validateOrganization(user);

//            Long organizationId =
//                    user.getOrganization().getId();
        	Long organizationId =
                    accessService.getOrganizationId(user);

            if (search == null || search.isBlank()) {

                patientPage =
                        patientRepository.findByOrganizationId(
                                organizationId,
                                pageable
                        );

            } else {

                patientPage =
                        patientRepository.searchPatientsByOrganization(
                                organizationId,
                                search,
                                pageable
                        );
            }

        }

        // ==========================
        // DATE FILTER
        // ==========================

        List<Patient> filteredPatients =
                patientPage.getContent()
                        .stream()
                        .filter(patient -> {

                            if (fromDate == null && toDate == null)
                                return true;

                            if (patient.getCreatedAt() == null)
                                return false;

                            LocalDate registered =
                                    patient.getCreatedAt().toLocalDate();

                            boolean valid = true;

                            if (fromDate != null) {

                                valid =
                                        !registered.isBefore(fromDate);
                            }

                            if (toDate != null) {

                                valid =
                                        valid &&
                                        !registered.isAfter(toDate);
                            }

                            return valid;

                        })

                        // ==========================
                        // STATUS FILTER
                        // ==========================

                        .filter(patient -> {

                            if (status == null ||
                                    status == PatientReportStatus.ALL) {

                                return true;
                            }

                            return getCurrentStatus(patient) == status;

                        })

                        .toList();

        List<PatientReportResponse> response =
                filteredPatients
                        .stream()
                        .map(this::mapResponse)
                        .toList();

        return new PageImpl<>(

                response,

                pageable,

                response.size()

        );
        
    } 
        
     // =========================================
     // MAP RESPONSE
     // =========================================

     private PatientReportResponse mapResponse(Patient patient) {

         Appointment latestAppointment = null;

         if (patient.getAppointments() != null &&
                 !patient.getAppointments().isEmpty()) {

             latestAppointment = patient.getAppointments()
                     .stream()
                     .reduce((first, second) -> second)
                     .orElse(null);
         }

         String diagnosticCenter = null;

         if (latestAppointment != null &&
                 latestAppointment.getDiagnosticCenter() != null) {

             diagnosticCenter =
                     latestAppointment.getDiagnosticCenter()
                             .getDcNameWithLocation();
         }

         String qcStatus = getQcStatus(latestAppointment);
         
         LocalDateTime qcApprovedDate =
        	        getQcApprovedDate(latestAppointment);

         String tat = calculateTat(patient, latestAppointment);

         return PatientReportResponse.builder()

                 .patientId(patient.getId())

                 .lmNo(String.format("HNC%03d", patient.getId()))

                 .proposalId(patient.getProposalId())

                 .patientName(patient.getPatientName())

                 .gender(patient.getGender())

                 .age(patient.getAge())

                 .dob(patient.getDob() != null
                         ? patient.getDob().toString()
                         : null)

                 .mobile(patient.getMobileNumber())

                 .email(patient.getEmail())

                 .address(patient.getAddress())

                 .city(patient.getCity())

                 .state(patient.getState())

                 .country(patient.getCountry())

                 .organizationName(

                         patient.getOrganization() != null

                                 ? patient.getOrganization().getOrganizationName()

                                 : null

                 )

                 .insuranceName(

                         patient.getInsurance() != null

                                 ? patient.getInsurance().getInsuranceName()

                                 : null

                 )

                 .diagnosticCenterName(diagnosticCenter)

                 .registrationDate(

                         patient.getCreatedAt() != null

                                 ? patient.getCreatedAt().toLocalDate()

                                 : null

                 )

                 .appointmentDate(

                         latestAppointment != null

                                 ? latestAppointment.getVisitDate()

                                 : null

                 )
                 
                 .qcApprovedDate(qcApprovedDate)

                 .medicalCompletedDate(

                         latestAppointment != null

                                 ? latestAppointment.getMedicalCompleteDate()

                                 : null

                 )

                 .reportUploadedDate(

                         latestAppointment != null

                                 ? latestAppointment.getReportUploadDate()

                                 : null

                 )

                 .qcStatus(qcStatus)

                 .currentStatus(

                         getCurrentStatus(patient).name()

                 )
                 .patientStatus(
                	        patient.getStatus() != null
                	                ? patient.getStatus().name()
                	                : "ACTIVE"
                	)
                 .cancellationReason(
                	        patient.getCancellationReason()
                	)

                 .tat(tat)

                 .build();

     }
     
     private PatientReportStatus getCurrentStatus(Patient patient) {

    	    if (patient.getAppointments() == null
    	            || patient.getAppointments().isEmpty()) {

    	        return PatientReportStatus.PATIENT_REGISTERED;
    	    }

    	    Appointment appointment = patient.getAppointments()

    	            .stream()

    	            .reduce((first, second) -> second)

    	            .orElse(null);

    	    if (appointment == null) {

    	        return PatientReportStatus.PATIENT_REGISTERED;
    	    }

    	    // ============================
    	    // QC STATUS
    	    // ============================

    	    TestReport report = testReportRepository

    	            .findTopByAppointmentIdOrderByUploadedAtDesc(
    	                    appointment.getId()
    	            )

    	            .orElse(null);

    	    if (report != null) {

    	        if ("APPROVED".equalsIgnoreCase(report.getQcStatus())) {

    	            return PatientReportStatus.QC_APPROVED;
    	        }

    	        if ("REJECTED".equalsIgnoreCase(report.getQcStatus())) {

    	            return PatientReportStatus.QC_REJECTED;
    	        }

    	        if ("PENDING".equalsIgnoreCase(report.getQcStatus())) {

    	            return PatientReportStatus.QC_PENDING;
    	        }

    	        return PatientReportStatus.REPORT_UPLOADED;
    	    }

    	    // ============================
    	    // MEDICAL COMPLETED
    	    // ============================

    	    if (appointment.getMedicalCompleteDate() != null) {

    	        return PatientReportStatus.MEDICAL_COMPLETED;
    	    }

    	    // ============================
    	    // APPOINTMENT COMPLETED
    	    // ============================

    	    if ("COMPLETED".equalsIgnoreCase(appointment.getStatus())) {

    	        return PatientReportStatus.APPOINTMENT_COMPLETED;
    	    }

    	    // ============================
    	    // APPOINTMENT BOOKED
    	    // ============================

    	    return PatientReportStatus.APPOINTMENT_SCHEDULED;

    	}
     
     private String calculateTat(
    	        Patient patient,
    	        Appointment appointment) {

    	    if (patient.getCreatedAt() == null ||
    	            appointment == null ||
    	            appointment.getVisitDate() == null) {

    	        return "-";
    	    }

    	    LocalDateTime registration =
    	            patient.getCreatedAt();

    	    LocalDateTime appointmentDate =
    	            appointment.getVisitDate().atStartOfDay();

    	    Duration duration =
    	            Duration.between(registration, appointmentDate);

    	    long hours = duration.toHours();

    	    if (hours < 24) {

    	        return hours + " hrs";
    	    }

    	    long days = hours / 24;

    	    long remainingHours = hours % 24;

    	    return days + " days " + remainingHours + " hrs";
    	}
     
     private LocalDateTime getQcApprovedDate(
    	        Appointment appointment) {

    	    if (appointment == null) {
    	        return null;
    	    }

    	    TestReport report =
    	            testReportRepository
    	                    .findTopByAppointmentIdOrderByUploadedAtDesc(
    	                            appointment.getId()
    	                    )
    	                    .orElse(null);

    	    if (report == null) {
    	        return null;
    	    }

    	    // QC approved nahi hai
    	    if (!"APPROVED".equalsIgnoreCase(report.getQcStatus())) {
    	        return null;
    	    }

    	    return report.getQcApprovedDate();
    	}
     
     private String getQcStatus(
    	        Appointment appointment) {

    	    if (appointment == null) {

    	        return "-";
    	    }

    	    TestReport report =
    	            testReportRepository
    	                    .findTopByAppointmentIdOrderByUploadedAtDesc(
    	                            appointment.getId()
    	                    )
    	                    .orElse(null);

    	    if (report == null) {

    	        return "-";
    	    }

    	    return report.getQcStatus();
    	}


    }
    
    

