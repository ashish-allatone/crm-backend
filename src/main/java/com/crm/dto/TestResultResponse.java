package com.crm.dto;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TestResultResponse {

    private Long appointmentId;
    private String patientName;

    private List<TestResultItemResponse> results;
    private String lmNo;
}