package com.crm.dto;



import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardResponse {

    private Long totalPatients;
    private Long totalSamples;
    private Long totalReports;

    private String avgTat;
    private String todayTat;
    private String weekTat;
    private String monthTat;
}
