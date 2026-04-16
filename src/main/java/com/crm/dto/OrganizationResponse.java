package com.crm.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrganizationResponse {

    private Long id;

    private String organizationName;
    private String contact;
    private Double creditLimit;
    private String code;
    private String address;

    private String country;
    private String state;
    private String city;

    private String paymentMode;
    private String currency;

    private String source;
    private String marketingPerson;
    private String turnAroundTime;
}