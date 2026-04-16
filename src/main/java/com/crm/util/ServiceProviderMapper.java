package com.crm.util;

import com.crm.dto.*;
import com.crm.entity.ServiceProvider;

public class ServiceProviderMapper {

    public static ServiceProvider toEntity(ServiceProviderRequest req) {

        ServiceProvider sp = new ServiceProvider();

        sp.setProviderType(req.getProviderType());
        sp.setNetwork(req.getNetwork());

        sp.setEffectiveDate(req.getEffectiveDate());
        sp.setTerminationDate(req.getTerminationDate());

        sp.setLicenseNumber(req.getLicenseNumber());

        sp.setName(req.getName());
        sp.setLandlineNo(req.getLandlineNo());

        sp.setAddress(req.getAddress());

        sp.setCountry(req.getCountry());
        sp.setState(req.getState());
        sp.setCity(req.getCity());

        sp.setPostalCode(req.getPostalCode());

        sp.setAboutUs(req.getAboutUs());
        sp.setSpecialties(req.getSpecialties());

        sp.setContactPersonName(req.getContactPersonName());
        sp.setContactMobile(req.getContactMobile());
        sp.setContactEmail(req.getContactEmail());

        return sp;
    }

    public static ServiceProviderResponse toResponse(ServiceProvider sp) {

        return ServiceProviderResponse.builder()
                .id(sp.getId())
                .providerType(sp.getProviderType())
                .network(sp.getNetwork())
                .effectiveDate(sp.getEffectiveDate())
                .terminationDate(sp.getTerminationDate())
                .licenseNumber(sp.getLicenseNumber())
                .name(sp.getName())
                .landlineNo(sp.getLandlineNo())
                .address(sp.getAddress())
                .country(sp.getCountry())
                .state(sp.getState())
                .city(sp.getCity())
                .postalCode(sp.getPostalCode())
                .aboutUs(sp.getAboutUs())
                .specialties(sp.getSpecialties())
                .contactPersonName(sp.getContactPersonName())
                .contactMobile(sp.getContactMobile())
                .contactEmail(sp.getContactEmail())
                .build();
    }
}