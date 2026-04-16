package com.crm.dto;

import lombok.Data;

@Data
public class PackageSchedule {
    private String ProposedApptDate;
    private String ProposedApptTime;
    private Integer VisitType;

    private String LabName;
    private String LabId;
    private String ApptPincode;
}
