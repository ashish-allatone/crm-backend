package com.crm.dto;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TestReportViewResponse {

    private Long appointmentId;

    private String patientName;
    private String gender;
    private Integer age;
    private String mobile;

    private String address;

    private String appointmentTime;
    private String qcStatus;
    private String uploadedBy;

    private List<TestReportItemResponse> reports;
}