package com.crm.dto;

import lombok.Data;

@Data
public class CurrencyRequest {

    private String currencyCode;   // INR, USD
    private String currencyName;   // Indian Rupee
    private Double rateToInr;      // conversion rate
    private Boolean isActive;
}