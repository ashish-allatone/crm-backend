package com.crm.dto;

import lombok.Data;

@Data
public class PatientTestRequest {

    private Long testId;
    private String testType;
    private String sampleType;
}