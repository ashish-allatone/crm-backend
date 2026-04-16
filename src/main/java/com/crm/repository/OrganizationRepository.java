package com.crm.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.crm.entity.Organization;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {
	@Query("""
		    SELECT o FROM Organization o
		    WHERE LOWER(o.organizationName) LIKE LOWER(CONCAT('%', :search, '%'))
		       OR LOWER(o.contact) LIKE LOWER(CONCAT('%', :search, '%'))
		       OR LOWER(o.code) LIKE LOWER(CONCAT('%', :search, '%'))
		       OR LOWER(o.city) LIKE LOWER(CONCAT('%', :search, '%'))
		""")
		Page<Organization> searchOrganizations(@Param("search") String search, Pageable pageable);
}