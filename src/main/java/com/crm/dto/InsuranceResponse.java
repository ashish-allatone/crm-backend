package com.crm.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InsuranceResponse {

    private Long id;
    private String insuranceName;
    private Long organizationId;
    private String organizationName;
    private Boolean isActive;

    // 👇 optional but recommended
    private String fileName;
    private String fileType;
    
    
}