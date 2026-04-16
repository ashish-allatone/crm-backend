package com.crm.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TestResponse {

    private Long id;

    private Long organizationId;
    private String organizationName;

    private String testName;
    private String shortName;
    private String testCode;

    private Boolean profileTest;

    private String testType;
    private String sampleType;
    private String testCategory;

    private String description;
    
}