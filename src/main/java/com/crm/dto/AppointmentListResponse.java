package com.crm.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AppointmentListResponse {

    private Long appointmentId;
    private Long patientId;

    private String patientName;
    private String mobile;

    private String ageGender;

    private String organizationName;
    private String serviceProviderName;
    private String insuranceName;

    private String visitDate;
    
    private String status;
    
    private String appointmentOutcome;
    
    private Double packageAmount;
    
    private String diagnosticCenterName;
    
    private String visitType;
    
    private String lmNo;
    
    private String qcStatus;
    private String qcApprovedDate;
}
