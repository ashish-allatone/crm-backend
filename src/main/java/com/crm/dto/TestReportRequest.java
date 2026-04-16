package com.crm.dto;

import lombok.Data;

@Data
public class TestReportRequest {

	private Long appointmentId;
	private String reportName;
	private String fileName;
	private String qcStatus;
	private String uploadedBy;
}