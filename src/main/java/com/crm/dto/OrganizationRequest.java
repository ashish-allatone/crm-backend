package com.crm.dto;

import lombok.Data;

@Data
public class OrganizationRequest {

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
    
    private String username;
    private String password;
}