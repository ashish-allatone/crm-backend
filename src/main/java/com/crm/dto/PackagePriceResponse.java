package com.crm.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PackagePriceResponse {

    private Long testId;
    private String testName;
    private Double price;

    private Long currencyId;       // for backend use
    private String currency;       // 🔥 ADD THIS
    private Double conversionRate; // 🔥 ADD
    private Double inrPrice;       // 🔥 ADD
    private String testType;
    private String sampleType;
}
