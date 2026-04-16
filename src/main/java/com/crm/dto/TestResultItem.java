package com.crm.dto;

import lombok.Data;

@Data
public class TestResultItem {

    private Long testId;

    private String resultValue;
    private String unit;
    private String referenceRange;
    private String remarks;
}