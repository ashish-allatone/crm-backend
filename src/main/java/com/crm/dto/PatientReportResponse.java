package com.crm.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientReportResponse {

    private Long patientId;

    private String lmNo;

    private String proposalId;

    private String patientName;

    private String gender;

    private Integer age;

    private String dob;

    private String mobile;

    private String email;

    private String address;

    private String city;

    private String state;

    private String country;

    private String organizationName;

    private String insuranceName;

    private String diagnosticCenterName;

    private LocalDate registrationDate;

    private LocalDate appointmentDate;
    
    private LocalDateTime qcApprovedDate;

    private LocalDate medicalCompletedDate;

    private LocalDate reportUploadedDate;

    private String qcStatus;

    private String currentStatus;

    private String tat;
    
    private String patientStatus;

    private String cancellationReason;
}
