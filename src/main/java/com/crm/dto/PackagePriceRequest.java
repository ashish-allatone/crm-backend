package com.crm.dto;

import lombok.Data;

@Data
public class PackagePriceRequest {
    private Long patientId;
    private Long testId;
    private Double price;
    private Long currencyId;
}
