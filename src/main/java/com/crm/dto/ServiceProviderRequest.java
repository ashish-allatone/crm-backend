package com.crm.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ServiceProviderRequest {

    private String providerType;
    private String network;

    private LocalDate effectiveDate;
    private LocalDate terminationDate;

    private String licenseNumber;

    private String name;
    private String landlineNo;

    private String address;
    private String country;
    private String state;
    private String city;
    private String postalCode;

    private String aboutUs;
    private String specialties;

    private String contactPersonName;
    private String contactMobile;
    private String contactEmail;

    // 🔐 login fields
    private String username;
    private String password;
}