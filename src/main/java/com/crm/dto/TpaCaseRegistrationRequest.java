package com.crm.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class TpaCaseRegistrationRequest {

    @JsonProperty("SourceId")
    private Long sourceId;

    @JsonProperty("ClientUniqueId")
    private String clientUniqueId;

    @JsonProperty("InsurerID")
    private Long insurerID;

    @JsonProperty("MemberDetails")
    private MemberDetails memberDetails;

    @JsonProperty("MemberId")
    private Integer memberId;

    @JsonProperty("RelationshipId")
    private Integer relationshipId;

    @JsonProperty("MedicalSource")
    private String medicalSource;

    @JsonProperty("RequirementStage")
    private Integer requirementStage;

    @JsonProperty("TestCategory")
    private List<String> testCategory;

    @JsonProperty("PackageSchedule")
    private List<PackageScheduleDto> packageSchedule;

    @JsonProperty("Remark")
    private String remark;

    @JsonProperty("AdditionalInformation")
    private String additionalInformation;

    @JsonProperty("link")
    private String link;
}