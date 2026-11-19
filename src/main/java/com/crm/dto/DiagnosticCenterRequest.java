package com.crm.dto;

import lombok.Data;

@Data
public class DiagnosticCenterRequest {

    private String dcCode;

    private String name;

    private String locationName;

    private String countryCode;

    private String stateName;

    private String districtName;

    private String cityName;

    private String pincode;

    private String primaryAddress;

    private String latitude;

    private String longitude;

    private Boolean isHomeVisitAvailable;
    
    private Boolean isCentreVisitAvailable;

    private Boolean isPaidHomeVisit;
}
