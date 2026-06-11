package com.crm.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.crm.entity.DiagnosticCenter;

public interface DiagnosticCenterRepository
        extends JpaRepository<DiagnosticCenter, Long> {

    List<DiagnosticCenter> findByPincodeAndActiveTrue(String pincode);

    List<DiagnosticCenter> findByCountryCodeAndActiveTrue(String countryCode);
    
    Optional<DiagnosticCenter> findByDcCode(
            String dcCode
    );
    
    List<DiagnosticCenter> findByActiveTrue();
    
    Page<DiagnosticCenter> findByActiveTrue(
            Pageable pageable
    );
    
    @Query("""
    	    SELECT d FROM DiagnosticCenter d
    	    WHERE d.active = true
    	    AND (
    	        LOWER(TRIM(d.name))
    	            LIKE LOWER(CONCAT('%', :search, '%'))

    	        OR LOWER(TRIM(d.countryCode))
    	            LIKE LOWER(CONCAT('%', :search, '%'))

    	        OR LOWER(TRIM(d.locationName))
    	            LIKE LOWER(CONCAT('%', :search, '%'))

    	        OR LOWER(TRIM(d.dcCode))
    	            LIKE LOWER(CONCAT('%', :search, '%'))
    	    )
    	""")
    	Page<DiagnosticCenter> searchDiagnosticCenter(
    	        @Param("search") String search,
    	        Pageable pageable
    	);
}
