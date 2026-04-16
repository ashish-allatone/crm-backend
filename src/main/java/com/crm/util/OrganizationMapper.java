package com.crm.util;

import com.crm.dto.OrganizationRequest;
import com.crm.dto.OrganizationResponse;
import com.crm.entity.Organization;

public class OrganizationMapper {

    public static Organization toEntity(OrganizationRequest req) {
        Organization org = new Organization();

        org.setOrganizationName(req.getOrganizationName());
        org.setContact(req.getContact());
        org.setCreditLimit(req.getCreditLimit());
        org.setCode(req.getCode());
        org.setAddress(req.getAddress());
        org.setCountry(req.getCountry());
        org.setState(req.getState());
        org.setCity(req.getCity());
        org.setPaymentMode(req.getPaymentMode());
        org.setCurrency(req.getCurrency());
        org.setSource(req.getSource());
        org.setMarketingPerson(req.getMarketingPerson());
        org.setTurnAroundTime(req.getTurnAroundTime());

        return org;
    }

    public static OrganizationResponse toResponse(Organization org) {
        return OrganizationResponse.builder()
                .id(org.getId())
                .organizationName(org.getOrganizationName())
                .contact(org.getContact())
                .creditLimit(org.getCreditLimit())
                .code(org.getCode())
                .address(org.getAddress())
                .country(org.getCountry())
                .state(org.getState())
                .city(org.getCity())
                .paymentMode(org.getPaymentMode())
                .currency(org.getCurrency())
                .source(org.getSource())
                .marketingPerson(org.getMarketingPerson())
                .turnAroundTime(org.getTurnAroundTime())
                .build();
    }
}