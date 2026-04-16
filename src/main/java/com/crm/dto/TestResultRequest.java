package com.crm.dto;

import java.util.List;

import lombok.Data;

@Data
public class TestResultRequest {

    private Long appointmentId;

    private List<TestResultItem> results;
}