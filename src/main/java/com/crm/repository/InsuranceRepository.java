package com.crm.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.crm.entity.Insurance;

public interface InsuranceRepository extends JpaRepository<Insurance, Long> {
	@Query("""
		    SELECT i FROM Insurance i
		    WHERE LOWER(i.insuranceName) LIKE LOWER(CONCAT('%', :search, '%'))
		""")
		Page<Insurance> searchInsurances(@Param("search") String search, Pageable pageable);
	
	Page<Insurance> findByOrganizationId(
	        Long organizationId,
	        Pageable pageable
	);
	
	@Query("""
		    SELECT i FROM Insurance i
		    WHERE i.organization.id = :organizationId
		      AND LOWER(i.insuranceName)
		          LIKE LOWER(CONCAT('%', :search, '%'))
		""")
		Page<Insurance> searchInsurancesByOrganization(
		        @Param("organizationId") Long organizationId,
		        @Param("search") String search,
		        Pageable pageable
		);
	
	List<Insurance> findByOrganizationId(Long organizationId);
}