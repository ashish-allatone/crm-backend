package com.crm.dto;

import java.util.List;

import lombok.Data;

@Data
public class InvoiceRequest {

    private Long organizationId;
    private Long currencyId;

    private String invoiceDate;
    private String dueDate;

    private String remark;

    // 🔥 Selected appointments
    private List<InvoiceItemRequest> items;
    private Double paidAmount;
}
