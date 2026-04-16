package com.crm.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import com.crm.entity.ServiceProvider;

public interface ServiceProviderRepository extends JpaRepository<ServiceProvider, Long> {
	@Query("""
		    SELECT s FROM ServiceProvider s
		    WHERE LOWER(TRIM(s.name)) LIKE LOWER(CONCAT('%', :search, '%'))
		       OR LOWER(TRIM(s.contactPersonName)) LIKE LOWER(CONCAT('%', :search, '%'))
		       OR LOWER(TRIM(s.providerType)) LIKE LOWER(CONCAT('%', :search, '%'))
		       OR LOWER(TRIM(s.city)) LIKE LOWER(CONCAT('%', :search, '%'))
		       OR LOWER(TRIM(s.country)) LIKE LOWER(CONCAT('%', :search, '%'))
		""")
		Page<ServiceProvider> searchServiceProvider(@Param("search") String search, Pageable pageable);
}