package com.crm.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InvoiceResponse {

    private Long invoiceId;
    private String invoiceNo;

    private String organizationName;
    private String invoiceDate;
    private String dueDate;

    private Double totalAmount;
    private Double paidAmount;
    private Double dueAmount;

    private String status;
}
