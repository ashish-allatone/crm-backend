package com.crm.dto;

import lombok.Data;

@Data
public class AppointmentRequest {

    private Long patientId;
    private Long organizationId;
    private Long serviceProviderId;

    private String visitDate;
    private String visitTime;
    private String status;
}