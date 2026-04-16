package com.crm.dto;

import java.util.List;

import lombok.Data;

@Data
public class PatientRequest {

    private String title;
    private String patientName;
    private String gender;

    private String mobileCountryCode;
    private String mobileNumber;

    private String dob;
    private Integer age;
    private String ageType;

    private String address;

    private String country;
    private String state;
    private String city;

    private String email;

    private String nationalIdNumber;
    private String passportNumber;

    private String currency;

    private String proposalId;

    private Long organizationId;
    private Long insuranceId;

    // 🔥 IMPORTANT
    private List<PatientTestRequest> tests;
}