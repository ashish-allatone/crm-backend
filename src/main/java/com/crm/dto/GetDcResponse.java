package com.crm.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class GetDcResponse {

    private Long TPAId;

    private Boolean IsHomeVisitAvailable;
    
    private Boolean IsCentreVisitAvailable;

    private List<DcItemResponse> DCList;
}