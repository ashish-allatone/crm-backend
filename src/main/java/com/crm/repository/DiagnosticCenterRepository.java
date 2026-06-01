package com.crm.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crm.entity.DiagnosticCenter;

public interface DiagnosticCenterRepository
        extends JpaRepository<DiagnosticCenter, Long> {

    List<DiagnosticCenter> findByPincodeAndActiveTrue(String pincode);

    List<DiagnosticCenter> findByCountryCodeAndActiveTrue(String countryCode);
    
    Optional<DiagnosticCenter> findByDcCode(
            String dcCode
    );
}
