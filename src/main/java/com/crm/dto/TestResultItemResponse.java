package com.crm.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TestResultItemResponse {

    private String testName;

    private String resultValue;
    private String unit;
    private String referenceRange;
    private String remarks;
}