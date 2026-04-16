package com.crm.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PatientTestResponse {

    private Long testId;
    private String testName;
    private String testType;
    private String sampleType;
}
