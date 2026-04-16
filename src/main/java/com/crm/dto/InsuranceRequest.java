package com.crm.dto;

import lombok.Data;

@Data
public class InsuranceRequest {
    private String insuranceName;
    private Long organizationId;
    private Boolean isActive;
}