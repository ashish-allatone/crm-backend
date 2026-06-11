package com.crm.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InvoiceItemResponse {

    private Long appointmentId;

    private String patientName;

    private String visitDate;

    private Double packageAmount;
}