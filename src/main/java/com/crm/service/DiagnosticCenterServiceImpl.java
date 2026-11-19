package com.crm.service;

import com.crm.dto.DiagnosticCenterResponse;
import com.crm.entity.DiagnosticCenter;
import com.crm.repository.DiagnosticCenterRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.crm.dto.DiagnosticCenterRequest;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DiagnosticCenterServiceImpl
        implements DiagnosticCenterService {

    private final DiagnosticCenterRepository repo;

    @Override
    public Page<DiagnosticCenterResponse> getDiagnosticCenters(
            int page,
            int size,
            String search
    ) {

        Pageable pageable = PageRequest.of(page, size);

        Page<DiagnosticCenter> dcPage;

        if (search == null || search.isEmpty()) {

        	dcPage = repo.findByActiveTrue(pageable);

        } else {

            dcPage = repo.searchDiagnosticCenter(
                    search,
                    pageable
            );
        }

        return dcPage.map(this::mapResponse);
    }
    
    @Override
    public DiagnosticCenterResponse create(
            DiagnosticCenterRequest req
    ) {

        DiagnosticCenter dc =
                new DiagnosticCenter();

        mapFields(dc, req);

        dc.setDcNameWithLocation(

                req.getName()
                + " - "
                + req.getLocationName()
        );

        dc.setActive(true);

        return mapResponse(
                repo.save(dc)
        );
    }
    
    @Override
    public DiagnosticCenterResponse getById(
            Long id
    ) {

        DiagnosticCenter dc = repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Diagnostic Center not found"
                        )
                );

        return mapResponse(dc);
    }
    
    @Override
    public DiagnosticCenterResponse update(
            Long id,
            DiagnosticCenterRequest req
    ) {

        DiagnosticCenter dc =
                repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Diagnostic Center not found"
                        )
                );

        mapFields(dc, req);

        dc.setDcNameWithLocation(

                req.getName()
                + " - "
                + req.getLocationName()
        );

        return mapResponse(
                repo.save(dc)
        );
    }
    
    @Override
    public void delete(Long id) {

        DiagnosticCenter dc = repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Diagnostic Center not found"
                        )
                );

        // ✅ SOFT DELETE
        dc.setActive(false);

        repo.save(dc);
    }
    
    private void mapFields(
            DiagnosticCenter dc,
            DiagnosticCenterRequest req
    ) {

        dc.setDcCode(
                req.getDcCode()
        );

        dc.setName(
                req.getName()
        );

        dc.setCountryCode(
                req.getCountryCode()
        );

        dc.setLocationName(
                req.getLocationName()
        );

        dc.setStateName(
                req.getStateName()
        );

        dc.setDistrictName(
                req.getDistrictName()
        );

        dc.setCityName(
                req.getCityName()
        );

        dc.setPincode(
                req.getPincode()
        );

        dc.setPrimaryAddress(
                req.getPrimaryAddress()
        );

        dc.setLatitude(
                req.getLatitude()
        );

        dc.setLongitude(
                req.getLongitude()
        );

        dc.setIsHomeVisitAvailable(
                req.getIsHomeVisitAvailable()
        );
        
        dc.setIsCentreVisitAvailable(
        	    req.getIsCentreVisitAvailable()
        	);

        dc.setIsPaidHomeVisit(
                req.getIsPaidHomeVisit()
        );
    }

    private DiagnosticCenterResponse mapResponse(
            DiagnosticCenter dc
    ) {

        return DiagnosticCenterResponse.builder()

                .id(dc.getId())

                .dcCode(dc.getDcCode())

                .name(dc.getName())

                .countryCode(dc.getCountryCode())

                .locationName(dc.getLocationName())

                .pincode(dc.getPincode())

                .isHomeVisitAvailable(
                        dc.getIsHomeVisitAvailable()
                )
                
                .isCentreVisitAvailable(
                	    dc.getIsCentreVisitAvailable()
                	)

                .isPaidHomeVisit(
                        dc.getIsPaidHomeVisit()
                )

                .primaryAddress(
                        dc.getPrimaryAddress()
                )
                .stateName(dc.getStateName())

                .districtName(dc.getDistrictName())

                .cityName(dc.getCityName())

                .latitude(dc.getLatitude())

                .longitude(dc.getLongitude())

                .build();
    }
}