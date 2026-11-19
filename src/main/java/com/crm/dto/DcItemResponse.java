package com.crm.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DcItemResponse {

    private Long Id;

    private String Name;

    private Long StateId;
    private String StateName;

    private Long DistrictId;
    private String DistrictName;

    private Long CityId;
    private String CityName;

    private Long LocationId;
    private String LocationName;

    private String PinCode;

    private String Latitude;
    private String Longitude;

    private String PrimaryAddress;

    private Boolean IsHomeVisitAvailable;
    
    private Boolean IsCentreVisitAvailable;

    private Boolean IsPaidHomeVisit;

    private String DCNameWithLocation;
}
