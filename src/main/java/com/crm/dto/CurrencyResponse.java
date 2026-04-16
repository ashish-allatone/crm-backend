package com.crm.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CurrencyResponse {

    private Long id;
    private String currencyCode;
    private String currencyName;
    private Double rateToInr;
    private Boolean isActive;
}