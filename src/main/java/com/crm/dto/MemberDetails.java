package com.crm.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class MemberDetails {

    @JsonProperty("Name")
    private String name;

    @JsonProperty("DOB")
    private String dob;

    @JsonProperty("Gender")
    private String gender;

    @JsonProperty("Mobile")
    private String mobile;

    @JsonProperty("CountryCode")
    private String countryCode;

    @JsonProperty("Country")
    private String country;

    @JsonProperty("Email")
    private String email;

    @JsonProperty("Address")
    private String address;

    @JsonProperty("City")
    private String city;

    @JsonProperty("State")
    private String state;

    @JsonProperty("Pincode")
    private String pincode;
}