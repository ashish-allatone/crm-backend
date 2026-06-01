package com.crm.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class PackageScheduleDto {

    @JsonProperty("ProposedApptDate")
    private String proposedApptDate;

    @JsonProperty("ProposedApptTime")
    private String proposedApptTime;

    @JsonProperty("VisitType")
    private Integer visitType;

    @JsonProperty("LabName")
    private String labName;

    @JsonProperty("LabId")
    private String labId;

    @JsonProperty("ApptAddress")
    private String apptAddress;

    @JsonProperty("ApptCity")
    private String apptCity;

    @JsonProperty("ApptPincode")
    private String apptPincode;

    @JsonProperty("Remark")
    private String remark;

    @JsonProperty("TPAId")
    private Long tpaId;
}
