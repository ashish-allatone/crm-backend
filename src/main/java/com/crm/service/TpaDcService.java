package com.crm.service;

import com.crm.dto.*;
import com.crm.entity.DiagnosticCenter;
import com.crm.repository.DiagnosticCenterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TpaDcService {

    private final DiagnosticCenterRepository repo;

    public Object getDc(GetDcRequest req) {

        // ✅ VALIDATE COUNTRY CODE
        if (req.getCountrycode() == null
                || req.getCountrycode().isBlank()) {

            return "Country code is required";
        }

        List<DiagnosticCenter> centers;

        // 🇮🇳 INDIA FLOW
        if ("IN".equalsIgnoreCase(req.getCountrycode())) {

            // ✅ PINCODE REQUIRED
            if (req.getPincode() == null
                    || req.getPincode().isBlank()) {

                return "Pincode is required for India";
            }

            centers = repo.findByPincodeAndActiveTrue(
                    req.getPincode()
            );

            // ✅ NO DC FOR INDIA
            if (centers.isEmpty()) {
                return "DC not available for the given pincode";
            }

        }

        // 🌍 FOREIGN FLOW
        else {

            centers = repo.findByCountryCodeAndActiveTrue(
                    req.getCountrycode()
            );

            // ✅ NO DC FOR FOREIGN
            if (centers.isEmpty()) {
                return "DC not available for the given country";
            }
        }

        boolean homeVisitAvailable = centers.stream()
                .anyMatch(c ->
                        Boolean.TRUE.equals(c.getIsHomeVisitAvailable())
                );

        boolean centreVisitAvailable = centers.stream()
                .anyMatch(c ->
                        Boolean.TRUE.equals(c.getIsCentreVisitAvailable())
                );

        // ✅ RESPONSE
        return GetDcResponse.builder()
                .TPAId(5L)
                .IsHomeVisitAvailable(homeVisitAvailable)
                .IsCentreVisitAvailable(centreVisitAvailable)
                .DCList(
                        centers.stream()
                                .map(this::mapDc)
                                .toList()
                )
                .build();
    }

    private DcItemResponse mapDc(DiagnosticCenter dc) {

    	 return DcItemResponse.builder()
    	            .Id(
    	                Long.parseLong(dc.getDcCode())
    	            )

                .Name(dc.getName())

                .StateId(dc.getStateId())
                .StateName(dc.getStateName())

                .DistrictId(dc.getDistrictId())
                .DistrictName(dc.getDistrictName())

                .CityId(dc.getCityId())
                .CityName(dc.getCityName())

                .LocationId(dc.getLocationId())
                .LocationName(dc.getLocationName())

                .PinCode(dc.getPincode())

                .Latitude(dc.getLatitude())
                .Longitude(dc.getLongitude())

                .PrimaryAddress(dc.getPrimaryAddress())

                .IsHomeVisitAvailable(dc.getIsHomeVisitAvailable())
                
                .IsCentreVisitAvailable(dc.getIsCentreVisitAvailable())

                .IsPaidHomeVisit(dc.getIsPaidHomeVisit())

                .DCNameWithLocation(dc.getDcNameWithLocation())

                .build();
    }
}
