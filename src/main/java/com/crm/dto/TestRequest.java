package com.crm.dto;

import lombok.Data;

@Data
public class TestRequest {

    private Long organizationId; // NULL = global

    private String testName;
    private String shortName;
    private String testCode;

    private Boolean profileTest;

    private String testType;     // Pathology, Radiology
    private String sampleType;   // Blood, Urine
    private String testCategory; // Normal, Profile

    private String description;
}