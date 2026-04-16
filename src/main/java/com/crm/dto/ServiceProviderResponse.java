package com.crm.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;

@Data
@Builder
public class ServiceProviderResponse {

    private Long id;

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
}