package com.crm.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TestReportItemResponse {

    private Long reportId;

    private String reportName;

    private String fileName;

    private String uploadDate;

    private String qcStatus;
    private String uploadedBy;
    
    private String lmNo;
}