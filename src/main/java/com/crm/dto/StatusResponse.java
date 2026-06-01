package com.crm.dto;



import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StatusResponse {

    private String Status;

    private String MahsRequestId;

    private String VisitType;

    private String VisitDate;

    private String MedicalCompleteDate;

    private String ReportUploadDate;

    private String HIStatus;

    private Boolean IsRescheduled;

    private String MedicalAddress;

    private String DiagnosticCenterName;
    
    private String VisitSlot;
}