package com.crm.util;

import com.crm.dto.*;
import com.crm.entity.*;

public class InsuranceMapper {

    public static Insurance toEntity(InsuranceRequest req, Organization org) {
        Insurance insurance = new Insurance();

        insurance.setInsuranceName(req.getInsuranceName());
        
        insurance.setIsActive(req.getIsActive() != null ? req.getIsActive() : true);
        insurance.setOrganization(org);

        return insurance;
    }

    public static InsuranceResponse toResponse(Insurance ins) {
        return InsuranceResponse.builder()
                .id(ins.getId())
                .insuranceName(ins.getInsuranceName())
                .isActive(ins.getIsActive())
                .organizationId(ins.getOrganization() != null ? ins.getOrganization().getId() : null)
                .organizationName(ins.getOrganization() != null ? ins.getOrganization().getOrganizationName() : "All")

                // 👇 NEW
                .fileName(ins.getFileName())
                .fileType(ins.getFileType())

                .build();
    }
}