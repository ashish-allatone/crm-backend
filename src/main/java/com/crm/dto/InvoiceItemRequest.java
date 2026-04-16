package com.crm.dto;

import lombok.Data;

@Data
public class InvoiceItemRequest {

    private Long appointmentId;
    private Double packageAmount;
}
