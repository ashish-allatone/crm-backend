package com.crm.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.crm.entity.Test;

public interface TestRepository extends JpaRepository<Test, Long> {
	@Query("""
		    SELECT t FROM Test t
		    WHERE LOWER(t.testName) LIKE LOWER(CONCAT('%', :search, '%'))
		       OR LOWER(t.testCode) LIKE LOWER(CONCAT('%', :search, '%'))
		       OR LOWER(t.testType) LIKE LOWER(CONCAT('%', :search, '%'))
		       OR LOWER(t.sampleType) LIKE LOWER(CONCAT('%', :search, '%'))
		""")
		Page<Test> searchTests(@Param("search") String search, Pageable pageable);
	
	Optional<Test> findByTestNameIgnoreCase(
	        String testName
	);
	
	Optional<Test> findByShortNameIgnoreCase(
	        String shortName
	);
	
	Page<Test> findByOrganizationId(
	        Long organizationId,
	        Pageable pageable
	);
	
	@Query("""
		    SELECT t
		    FROM Test t
		    WHERE t.organization.id = :organizationId
		    AND (
		         LOWER(t.testName) LIKE LOWER(CONCAT('%', :search, '%'))
		      OR LOWER(t.testCode) LIKE LOWER(CONCAT('%', :search, '%'))
		      OR LOWER(t.testType) LIKE LOWER(CONCAT('%', :search, '%'))
		      OR LOWER(t.sampleType) LIKE LOWER(CONCAT('%', :search, '%'))
		    )
		""")
		Page<Test> searchTestsByOrganization(
		        @Param("organizationId") Long organizationId,
		        @Param("search") String search,
		        Pageable pageable
		);
	List<Test> findByOrganizationId(Long organizationId);
	
	Optional<Test> findByShortNameIgnoreCaseAndOrganizationId(
	        String shortName,
	        Long organizationId
	);
}