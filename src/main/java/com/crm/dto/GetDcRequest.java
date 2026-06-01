package com.crm.dto;

import lombok.Data;



@Data
public class GetDcRequest {

    private String insuranceCompanyID;

    private String proposalNumber;

    private String testName;

    private String pincode;

    private String countrycode;
}