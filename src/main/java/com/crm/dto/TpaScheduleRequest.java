package com.crm.dto;

import java.util.List;

import lombok.Data;

@Data
public class TpaScheduleRequest {

    private Integer SourceId;
    private String ClientUniqueId;
    private Integer InsurerID;

    private MemberDetails MemberDetails;
    private List<String> TestCategory;
    private List<PackageSchedule> PackageSchedule;
}