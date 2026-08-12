package com.crm.dto;

import lombok.Builder;
import java.util.List;
import lombok.Data;

@Data
@Builder
public class AppointmentResponse {

    private Long id;

    private String patientName;
    private String organizationName;
    private String serviceProviderName;

    private String visitDate;
    private String visitTime;

    private String status;
    
    private String appointmentOutcome;

    // 🔥 ADD THESE (MANDATORY)
    private Long patientId;
    private Long organizationId;
    private Long serviceProviderId;
    private List<PatientTestResponse> tests;
    
    private Long diagnosticCenterId;

    private String diagnosticCenterName;

    private String visitType;

    private String visitSlot;

    private String medicalAddress;
    
    private String lmNo;
}